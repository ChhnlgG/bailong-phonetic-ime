// Compile with C++17, link librime, dynamically load the distribution's Lua plugin if needed.
#include <rime_api.h>
#include <dlfcn.h>
#include <cassert>
#include <string>
#include <vector>
#include <algorithm>
#include <iostream>
using namespace std;
struct Item{string text,comment;};
struct State{string preedit;vector<Item> items;};
RimeApi* api;
RimeSessionId s;
State state(){
  State x;RIME_STRUCT(RimeContext,c);assert(api->get_context(s,&c));
  if(c.composition.preedit)x.preedit=c.composition.preedit;
  for(int i=0;i<c.menu.num_candidates;i++){const auto &m=c.menu.candidates[i];x.items.push_back({m.text,m.comment?m.comment:""});}
  api->free_context(&c);return x;
}
string commit(){
  string text;RIME_STRUCT(RimeCommit,c);
  if(api->get_commit(s,&c)){text=c.text;api->free_commit(&c);}
  return text;
}
void keys(string input){for(unsigned char ch:input)api->process_key(s,ch,0);}
void reset(){api->process_key(s,0xff1b,0);api->clear_composition(s);commit();}
State type(string input) {api->clear_composition(s);keys(input);return state();}
void require(bool ok,string why){if(!ok){cerr<<"FAIL "<<why<<endl;exit(1);}}
void expected(string code,string word,string display=""){
  auto x=type(code);cout<<code<<" | "<<x.preedit<<" | ";
  for(auto &m:x.items)cout<<m.text<<"("<<m.comment<<") ";cout<<endl;
  require(!x.items.empty()&&x.items[0].text==word,"first "+word);
  if(!display.empty())require(x.preedit==display,"preedit "+display);
}
void choose(string code,string word) {
  auto r=type(code);int i=0;for(auto &v:r.items){if(v.text==word){api->process_key(s,'1'+i,0);require(commit()==word,"commit "+word);return;}i++;}
  require(false,"selectable "+word);
}
bool has(const State &s,string word,string tag){
  for(auto &m:s.items)if(m.text==word&&m.comment==tag)return true;
  return false;
}
// write normally lands on page 2. Read the whole menu, not just page_size entries.
void check_prefix(const string& label,bool preferWrite,bool newInput=true){
  State x=newInput?type("rxy"):state();
  require(x.preedit=="raɪ"&&!x.items.empty()&&x.items[0].text=="rye"&&x.items[0].comment=="首选",
          label+": exact /raɪ/ still leads");
  RimeCandidateListIterator it{};
  require(api->candidate_list_begin(s,&it),label+": candidate list");
  int right=-1,write=-1,index=0;
  bool pastExact=false,pastFuzzy=false;
  while(api->candidate_list_next(&it)){
    const auto& item=it.candidate;
    string word=item.text,tag=item.comment?item.comment:"";
    if(tag=="补全"){
      pastExact=pastFuzzy=true;
      if(word=="right")right=index;
      if(word=="write")write=index;
    }else if(tag=="近音"){
      require(!pastFuzzy,label+": near sound after a completion");pastExact=true;
    }else require(!pastExact,label+": exact match displaced");
    ++index;
  }
  api->candidate_list_end(&it);
  cout<<label<<" /raɪ/ | right #"<<right+1<<", write #"<<write+1<<endl;
  require(right>=0&&write>=0&&(preferWrite?write<right:right<write),label+": completion order");
}
int main(int argc,char**argv){
 assert(argc==4);
 api=rime_get_api();
 void* plugin=dlopen(argv[3],RTLD_NOW|RTLD_GLOBAL);
 if(!plugin){cerr<<dlerror()<<endl;return 2;}
 auto f=(void(*)())dlsym(plugin,"_Z23rime_require_module_luav");if(f)f();
 require(api->find_module("lua"),"librime-lua registered");
 const char* modules[]={"default","lua",nullptr};
 RIME_STRUCT(RimeTraits,traits);traits.shared_data_dir=argv[1];traits.user_data_dir=argv[2];
 traits.modules=modules;traits.app_name="rime.bailongv02test";traits.min_log_level=2;traits.log_dir="";
 api->setup(&traits);api->initialize(&traits);
 if(api->start_maintenance(true))api->join_maintenance_thread();
 s=api->create_session();require(api->select_schema(s,"bailong_ipa_v02"),"v0.2 schema");
 cout<<"librime "<<api->get_version()<<" + Lua"<<endl;
 expected("kat","cat","kæt");require(state().items[0].comment=="首选","visible first-exact tag");require(has(state(),"kat","精确"),"visible exact tag");expected("xsip","ship","ʃɪp");expected("xsxip","sheep","ʃiːp");
 auto t=type("ket");require(has(t,"cat","近音"),"neighbor cat listed");
 t=type("kta");require(has(t,"cat","近音"),"one swapped phoneme");
 api->process_key(s,' ',0);require(commit().empty(),"do not auto-commit fuzzy");
 choose("kta","cat");
 reset();api->process_key(s,'7',5);require(!api->get_option(s,"bailong_fuzzy"),"physical fuzzy shortcut off");
 require(!has(type("ket"),"cat","近音"),"fuzzy disabled");
 reset();api->process_key(s,'&',5);require(api->get_option(s,"bailong_fuzzy"),"physical fuzzy shortcut on");
 require(has(type("kqmpy"),"computer","补全"),"prefix is completion");
 require(type("zzzzzzzz").items.empty(),"no-match input");api->process_key(s,' ',0);require(commit().empty(),"no raw commit on invalid input");
 reset();require(!api->get_option(s,"bailong_context"),"desktop context off by default");
 // Context off: previously committed words and the current explicit phrase are different.
 choose("qkrxcs","across");choose("xdq","the");expected("sxi","see","siː");
 reset();expected("qkrxcs;xdq;sxi","across the sea","əkrɔːs | ðə | siː");
 reset();choose("plxiz","please");check_prefix("context off",false);
 reset();
 api->process_key(s,'8',5);require(api->get_option(s,"bailong_context"),"physical context shortcut on");
 choose("xy","I");choose("kan","can");expected("sxi","see","siː");
 reset();choose("qkrxcs","across");choose("xdq","the");expected("sxi","sea","siː");
 reset();choose("plxiz","please");expected("rxyt","write","raɪt");
 reset();choose("txrrn","turn");expected("rxyt","right","raɪt");
 reset();choose("txrrn","turn");check_prefix("turn",false);
 reset();choose("plxiz","please");api->set_option(s,"_password",True);
 check_prefix("switched to password",false);
 api->set_option(s,"_password",False);check_prefix("password cleared history",false);
 reset();choose("plxiz","please");check_prefix("please",true);
 api->process_key(s,'8',5);require(!api->get_option(s,"bailong_context"),"context switched off");
 check_prefix("disabled mid-composition",false,false);
 api->process_key(s,'8',5);require(api->get_option(s,"bailong_context"),"context switched back on");
 check_prefix("reenabling cannot replay prior history",false,false);
 reset();choose("qkrxcs","across");choose("xdq","the");
 api->set_property(s,"client_app","another.exe");expected("sxi","see","siː");
 reset();expected("xy;kan;sxi","I can see","aɪ | kæn | siː");
 reset();expected("qkrxcs;xdq;sxi","across the sea","əkrɔːs | ðə | siː");
 api->set_option(s,"_password",True);
 reset();choose("qkrxcs","across");choose("xdq","the");expected("sxi","see","siː");
 api->set_option(s,"_password",False);reset();
 api->destroy_session(s);api->finalize();
 cout<<"PASS: labeled edits, exact ranking, context commands/resets, two phrase compositions."<<endl;
}
