#!/usr/bin/env python3
"""Printable Chinese introduction and key card, from the canonical keyboard map."""
import io,json,fitz
from pathlib import Path
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics as f
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor
ROOT=Path(__file__).resolve().parents[1]
rows=json.loads((ROOT/'desktop/keys.json').read_text(encoding='utf-8'))
BR='/usr/share/fonts/truetype/dejavu/'
for name,src in [('zh',io.BytesIO(fitz.Font(fontname='cjk').buffer)),('ipa',BR+'DejaVuSans.ttf'),('lat',BR+'DejaVuSans-Bold.ttf'),('code',BR+'DejaVuSansMono.ttf')]:
 f.registerFont(TTFont(name,src))
W,H=730,920
p=canvas.Canvas(str(ROOT/'desktop/Bailong-IPA-Guide.pdf'),pagesize=(W,H),pageCompression=1)
p.setTitle('白珑音拼 0.2.1 · 快速上手和键位卡')
p.setAuthor('白珑音拼')
bg='#f8f7fc'; ink='#1d1533'; sub='#5b516d'; violet='#5d4397'; dark='#211730'; mint='#98f2d6'; green='#166353'; white='#ffffff'; lav='#e7ddfd'
def rect(x,y,w,h,fill,r=0):
 p.setFillColor(HexColor(fill))
 p.roundRect(x,H-y-h,w,h,r,stroke=0,fill=1)
def text(s,x,y,sz=16,col=ink,font='zh',align='l'):
 w=f.stringWidth(s,font,sz);p.setFillColor(HexColor(col));p.setFont(font,sz)
 if align=='r':x-=w
 if align=='c':x-=w/2
 assert x>=0 and x+w<=W, (s,x,w)
 p.drawString(x,H-y,s)
def inline(segments,x,y):
 for msg,sz,col,font in segments:
  text(msg,x,y,sz,col,font)
  x+=f.stringWidth(msg,font,sz)
def header(n,title,des):
 rect(0,0,W,H,bg)
 rect(0,0,W,170,dark)
 for k,h in enumerate([11,18,27,18,11]):rect(40+10*k,46-h/2,5,h,mint if k<3 else '#d7b5fd',2)
 text('BAILONG IPA  /  0.2.1',106,51,12,mint,'code')
 text(f'0{n} / 03',686,51,12,mint,'code','r')
 text(title,40,112,38,white)
 text(des,43,148,16,'#e7dcfb')
def footer(s):
 rect(40,864,650,1,'#d7cbe7');text(s,42,892,13,sub)
 p.showPage()
def section(n,title,y):
 rect(42,y-22,38,29,violet,8);text(n,61,y-3,13,white,'lat','c')
 text(title,95,y,24,ink)
def lines(a,x,y,size=16,inc=27,c=sub):
 for j,s in enumerate(a):text(s,x,y+inc*j,size,c)
def feature(y,label,headline,example1,example2,body):
 rect(41,y,648,169,white,16)
 text(label,61,y+34,13,green,'code')
 text(headline,62,y+68,24)
 rect(62,y+82,605,42,'#e9f5f0',9)
 text(example1,77,y+110,17,green,'ipa')
 if example2:text(example2,649,y+110,16,violet,'code','r')
 text(body,63,y+151,15,sub)
header(1,'按音标打英文','不是语音转文字。按读音拼，再选英文候选。')
feature(198,'01 / EXACT','读音 → 英文','/θruː/  →  through / threw / thru','xtrxu','同音词可以有不同拼写，选你需要的那一个。')
feature(381,'02 / NEAR SOUND','模糊一个音，也能找词','/ket/  →  cat  (near)','ket','精确候选优先；带「近音」的词需点击或用数字选，不会被空格自动接受。')
feature(564,'03 / CONTEXT','同一个读音，前文不一样','I can → see     |     across the → sea','sxi','开「语境／前词」后用最近两词调整首选，并不会替你编整句话。')
rect(42,757,646,80,lav,14)
text('连拼短语',59,790,19,violet)
text('词与词之间点「词界」，电脑按分号。最多连四词，再一起上屏。',59,818,16)
footer('白珑音拼 0.2.1   /   Android 与 Windows 共用美式英语离线词典')
header(2,'40 个音标键','手机点大字音标；电脑按小字键码。x 是扩展前缀，先后按，不需同时按。')
text('前 2 排为元音，后 3 排为辅音。',42,209,16,sub)
for i,row in enumerate(rows):
 for j,(_,sym,code) in enumerate(row):
  x=42+81*j;y=231+68*i
  rect(x,y,73,59,lav if i<2 else white,10)
  text(sym,x+36.5,y+28,24,violet if i<2 else ink,'ipa','c')
  text(code,x+36.5,y+48,13,green,'code','c')
section('01','四组熟悉的音',603)
for i,(sounds,keys,word) in enumerate([('k æ t','kat','cat'),('s iː','sxi','see / sea'),('ʃ ɪ p','xsip','ship'),('ʃ iː p','xsxip','sheep'),('r aɪ t','rxyt','right / write'),('θ r uː','xtrxu','through')]):
 x=42+327*(i%2);y=624+41*(i//2)
 rect(x,y,318,34,white,7)
 text(sounds,x+10,y+22,14,ink,'ipa')
 text(keys,x+92,y+22,14,green,'code')
 text(word,x+174,y+22,13,ink,'lat')
section('02','不同教材的写法',791)
text('/ɚ/ → ə + r      /ɝ/ → ɜː + r      /ɛ/ → e      /i/ → iː      /u/ → uː      /ɹ/ → r',43,824,16,sub,'ipa')
footer('用美式英语宽式标音依序拼读，不必输重音。')
header(3,'安装与操作','先在应用试打或用记事本测试。测试版不必替换你原来的输入法。')
section('A','Android · 7.0 及以上',218)
lines(['安装 APK，打开「白珑音拼」就能试打，不必先启用系统键盘。',
       '满意后点「启用键盘」，打开系统开关，再点「切换输入法」选白珑音拼。',
       '顶部「模糊／语境」可开关，下方「换」回原输入法。',
       '同签名的 0.1.0 测试版可以覆盖升级；无需关闭系统安全防护。'],45,252)
rect(41,355,648,70,'#e9f5f0',10)
lines(['不申请联网权限，不读剪贴板，不存输入历史。语境默认开，可在键盘顶部关闭。',
       '普通文本栏最多查看光标前 64 字符，只临时提取最近两词；密码等受保护栏不读。'],
      57,381,14.7,25,green)
section('W','Windows · 小狼毫',480)
lines(['用官方支持 Lua 的小狼毫。此包不含小狼毫程序，也不替换 0.1 方案。',
       '托盘右键打开「用户文件夹」，把电脑包内 rime 目录下这三项放进去：'],45,516)
rect(41,566,648,97,white,10)
for j,a in enumerate(['bailong_ipa_v02.schema.yaml','bailong_ipa_v02_data/','lua/bailong_ipa_v02.lua']):
 text(a,57,591+26*j,15,green,'code')
lines(['重新部署，选「白珑音拼 0.2」。空格选首项（近音除外），数字键选候选。',
       'Ctrl+Shift+7 切换近音，Ctrl+Shift+8 切换前词，亦可从方案选单切换。',
       '前词默认关闭，只用本方案本会话已提交的词，不读其他应用的文本。'],45,693,15.5)
text('小狼毫官方下载',45,789,15,violet)
p.linkURL('https://rime.im/download/',(44,H-796,165,H-768),relative=0)
text('更多排障见 Windows 压缩包中的「01-安装说明.txt」。',45,822,15,sub)
footer('安卓模拟框架和 Rime 引擎验证通过；未在实体 Android 手机或 Windows 桌面实装。')
p.save()
print(ROOT/'desktop/Bailong-IPA-Guide.pdf')
