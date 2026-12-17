-- Bailong Phonetic 0.2, compatible with maintained librime-lua (Lua 5.4).
-- Only bundled static data is opened; no network, OS/editor access, or persistent user history.
local M = {}
local D
local EMPTY={}
local function words(s)
  local p,q
  s=(s or ""):lower():gsub("’","'")
  for w in s:gmatch("[a-z]+['a-z]*") do p,q=q,w end
  if p then return {p,q} end
  if q then return {q} end
  return {}
end
local function left_next(seed,w)
  if w:find(" ",1,true) then return words(w) end
  if not w:match("^[a-zA-Z]+['a-zA-Z]*$") then return {} end
  if #seed>0 then return {seed[#seed],w:lower()} end
  return {w:lower()}
end
local function ranked(a,b)
  if a.cost~=b.cost then return a.cost<b.cost end
  if a.score~=b.score then return a.score>b.score end
  if #a.word~=#b.word then return #a.word<#b.word end
  return a.word<b.word
end
local function trim(t,n)
  if #t>n then for i=#t,n+1,-1 do t[i]=nil end end
  return t
end
local function add(t,word,kind,score,cost)
  local m={word=word,kind=kind,score=score,cost=cost}
  if not t[word] or ranked(m,t[word]) then t[word]=m end
end
local function list(t,n)
  local x={}
  for _,v in pairs(t) do x[#x+1]=v end
  table.sort(x,ranked)
  return trim(x,n)
end
local function path()
  return rime_api.get_user_data_dir().."/bailong_ipa_v02_data/"
end
local function read(name,mode)
  local handle=io.open(path()..name,mode or "rb")
  if not handle then error("Missing Bailong IPA 0.2 data: "..name) end
  return handle
end
local function load()
  if D then return D end
  local x={code={},word={},freq={},sym={},units={},near={},weights={},max_boost=0}
  for line in read("keys.tsv"):lines("L") do
    local k,s=line:match("^([a-z]+)\t([^\r\n]+)")
    if k and s then x.sym[k]=s;x.units[#x.units+1]=k end
  end
  assert(#x.units==40,"Incomplete Bailong IPA key map")
  for line in read("fuzzy-pairs.txt"):lines("L") do
    local a,b=line:match("^([a-z]+)%s+([a-z]+)%s*$")
    if a and b and x.sym[a] and x.sym[b] then
      x.near[a]=x.near[a] or {};x.near[a][b]=1
      x.near[b]=x.near[b] or {};x.near[b][a]=1
    end
  end
  for line in read("contexts.tsv"):lines("L") do
    local key,rank=line:match("^([^#]+\t[^%\t]+)\t([0-9]+)")
    if key and rank then
      local score=tonumber(rank)
      x.weights[key]=score
      x.max_boost=math.max(x.max_boost,score)
    end
  end
  local f=read("lexicon.bin")
  local b=f:read("*a");f:close()
  local magic,n,notice=string.unpack(">c4I4I4",b)
  assert(magic=="BLI1" and n>100000 and n<500000 and notice<200000,"Bad Bailong IPA dictionary")
  local i=13+notice
  for j=1,n do
    local a,len,w,at=string.unpack(">BBI2",b,i)
    x.code[j]=b:sub(at,at+a-1)
    x.word[j]=b:sub(at+a,at+a+len-1)
    x.freq[j]=w
    i=at+a+len
  end
  assert(i==#b+1,"Truncated Bailong IPA dictionary")
  x.size=n;D=x;return D
end
local function boost(x,p,w)
  if #p==0 then return 0 end
  local tail=p[#p];w=w:lower()
  local a=x.weights[tail.."\t"..w] or 0
  if #p>=2 then a=math.max(a,x.weights[p[#p-1].." "..tail.."\t"..w] or 0) end
  return a
end
local function boundary(x,k,after)
  local a,b=1,x.size+1
  while a<b do
    local mid=(a+b)//2;local code=x.code[mid]:sub(1,#k)
    if code<k or after and code==k then a=mid+1 else b=mid end
  end
  return a
end
local function exact(x,k,left,limit)
  local i=boundary(x,k,false);local v={}
  while x.code[i]==k do
    local w=x.word[i];add(v,w,"exact",x.freq[i]+boost(x,left,w),0);i=i+1
  end
  return list(v,limit)
end
local function units(x,s)
  local r,offset={},{}
  local i=1
  while i<=#s do
    local len=s:sub(i,i)=="x" and 2 or 1
    local k=s:sub(i,i+len-1)
    if not x.sym[k] then return {},{} end
    r[#r+1]=k;offset[#r]=i;i=i+len
  end
  offset[#r+1]=i;return r,offset
end
local function near_by(x,s,broad,left,known,partial)
  local a,offset=units(x,s)
  if #a<3 or #a>14 then return EMPTY end
  local edits={}
  local function edit(k,c)
    if (not edits[k] or c<edits[k]) and k~=s and not (partial and c>=4) then edits[k]=c end
  end
  for i,p in ipairs(a) do
    local l=s:sub(1,offset[i]-1)
    local rest=s:sub(offset[i+1])
    local sim=x.near[p] or EMPTY
    for key in pairs(sim) do if key~=p then edit(l..key..rest,1) end end
    if i<#a and a[i+1]~=p then edit(l..a[i+1]..p..s:sub(offset[i+2]),2) end
    edit(l..rest,2)
    for _,k in ipairs(x.units) do
      if broad and k~=p and not sim[k] then edit(l..k..rest,4) end
      if k~=p then edit(l..k..s:sub(offset[i]),3) end
    end
  end
  for _,k in ipairs(x.units) do edit(s..k,3) end
  local group={}
  for k,c in pairs(edits) do
    local i=boundary(x,k,false);local n=0
    while x.code[i]==k and n<8 do
      local w,r=x.word[i],x.freq[i]
      if not known[w] and r>=(c>=4 and 360 or 260) then
        add(group,w,"fuzzy",r+boost(x,left,w)//3,c)
      end
      i=i+1;n=n+1
    end
  end
  return list(group,8)
end
local function one(x,s,left,fuzz,complete)
  if s=="" or #s>80 then return {} end
  local out=exact(x,s,left,200);local seen={}
  local start,last=boundary(x,s,false),boundary(x,s,true)
  for _,v in ipairs(out) do seen[v.word]=true end
  while x.code[start]==s do start=start+1 end
  local m=#out
  if fuzz then
    for _,a in ipairs(near_by(x,s,m==0,left,seen,start<last)) do
      out[#out+1]=a;seen[a.word]=true
    end
  end
  if complete then
    -- Score before the cutoff; skip rows whose best possible score cannot make it.
    local top={}
    local max_bonus=#left>0 and x.max_boost or 0
    for i=start,last-1 do
      local merit=x.freq[i]*4-#x.code[i]*5
      if #top<32 or merit+max_bonus>top[32].merit then
        if max_bonus~=0 then merit=merit+boost(x,left,x.word[i]) end
        if #top<32 or merit>top[32].merit then
          local at=math.min(#top+1,32)
          while at>1 and merit>top[at-1].merit do top[at]=top[at-1];at=at-1 end
          top[at]={i=i,merit=merit}
        end
      end
    end
    local n=0
    for _,value in ipairs(top) do
      local w=x.word[value.i]
      if not seen[w] then
        out[#out+1]={word=w,kind="completion",score=value.merit,cost=9}
        seen[w]=true;n=n+1
        if n==10 then break end
      end
    end
  end
  return out
end
local function search(x,s,left,fuzzy)
  if not s:find(";",1,true) then return one(x,s,left,fuzzy,true) end
  local parts={}
  for p in (s..";"):gmatch("([^;]*);") do parts[#parts+1]=p end
  local trailing=parts[#parts]==""
  if #parts>4 then return EMPTY end
  if trailing then parts[#parts]=nil end
  -- The optional session history seeds the phrase; its own words always provide context.
  local beam={{word="",left=left,kind="exact",score=0,cost=0}}
  for i,p in ipairs(parts) do
    if p=="" then return EMPTY end
    local branch={}
    for _,b in ipairs(beam) do
      local scores=one(x,p,b.left,fuzzy and b.cost==0,i==#parts and not trailing)
      for j=1,math.min(#scores,5) do
        local a=scores[j]
        if b.kind=="exact" or a.kind=="exact" then
          branch[#branch+1]={
            word=b.word=="" and a.word or (b.word.." "..a.word),
            left=left_next(b.left,a.word),
            kind=a.kind=="exact" and b.kind or a.kind,
            score=a.score+b.score,cost=a.cost+b.cost}
        end
      end
    end
    table.sort(branch,ranked);beam=trim(branch,8)
  end
  local result,seen={},{}
  for _,b in ipairs(beam) do
    if b.word~="" and not seen[b.word] then result[#result+1]=b;seen[b.word]=true end
  end
  return result
end
local function display(d,s)
  local out={};local i=1
  while i<=#s do
    local c=s:sub(i,i)
    if c==";" then out[#out+1]=" | ";i=i+1
    else
      local len=c=="x" and 2 or 1
      local sym=d.sym[s:sub(i,i+len-1)]
      out[#out+1]=sym or (c=="x" and "·" or c)
      i=i+len
    end
  end
  return table.concat(out)
end
local function clean(ctx)
  ctx:set_property("bailong_prev","")
  ctx:set_property("bailong_time","0")
end
local function safe_mode(ctx)
  return ctx:get_option("bailong_context") and not ctx:get_option("ascii_mode") and not ctx:get_option("_password")
end
M.processor={}
function M.processor.init(env)
  local ctx=env.engine.context
  clean(ctx)
  env.last_app=ctx:get_property("client_app") or ""
  env.connection=ctx.commit_notifier:connect(function(c)
    if not safe_mode(c) then clean(c);return end
    local selected=c:get_selected_candidate()
    if not selected or not selected.type:match("^bailong_") then clean(c);return end
    local w=c:get_commit_text()
    if not w:match("^[a-zA-Z][a-zA-Z' %-]*$") or #w>55 then clean(c);return end
    local age=os.time()-(tonumber(c:get_property("bailong_time") or "") or 0)
    local prior=age<=25 and words(c:get_property("bailong_prev")) or EMPTY
    c:set_property("bailong_prev",table.concat(left_next(prior,w)," "))
    c:set_property("bailong_time",tostring(os.time()))
  end)
end
function M.processor.fini(env)
  if env.connection then env.connection:disconnect();env.connection=nil end
end
function M.processor.func(k,env)
  if k:release() then return 2 end
  local ctx=env.engine.context
  local app=ctx:get_property("client_app") or ""
  if app~=env.last_app then clean(ctx);env.last_app=app end
  local key=k:repr()
  local shortcut=k:ctrl() and k:shift() and not k:alt() and not k:super()
  if shortcut and (k.keycode==55 or k.keycode==38) then
    ctx:set_option("bailong_fuzzy",not ctx:get_option("bailong_fuzzy"))
    ctx:refresh_non_confirmed_composition()
    return 1
  elseif shortcut and (k.keycode==56 or k.keycode==42) then
    clean(ctx);ctx:set_option("bailong_context",not ctx:get_option("bailong_context"))
    ctx:refresh_non_confirmed_composition()
    return 1
  end
  if not safe_mode(ctx) or key=="Escape" or ((not ctx:is_composing()) and key~="space" and not key:match("^[a-z]$")) then
    clean(ctx)
  end
  if key=="space" and ctx:is_composing() then
    local best=ctx:get_selected_candidate()
    if not best or best.type=="bailong_fuzzy" then return 1 end
  end
  return 2
end
M.translator={}
function M.translator.init(env)env.data=load() end
function M.translator.func(input,seg,env)
  if #input>80 or not input:match("^[a-z][a-z;]*$") then return end
  local c=env.engine.context
  local left=EMPTY
  if safe_mode(c) and os.time()-(tonumber(c:get_property("bailong_time") or "") or 0)<=25 then
    left=words(c:get_property("bailong_prev"))
  end
  local results=search(env.data,input,left,c:get_option("bailong_fuzzy"))
  local pre=display(env.data,input)
  for i,m in ipairs(results) do
    local comment=m.kind=="fuzzy" and "近音" or m.kind=="completion" and "补全" or (i==1 and "首选" or "精确")
    local cand=Candidate("bailong_"..m.kind,seg.start,seg._end,m.word,comment)
    cand.preedit=pre
    cand.quality=1000-i
    yield(cand)
  end
end
return M
