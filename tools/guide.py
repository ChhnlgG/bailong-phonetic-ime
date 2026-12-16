#!/usr/bin/env python3
"""Generate the printable keyboard map using the same key data as the two engines."""
import io,json,fitz
from pathlib import Path
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics as fm
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.colors import HexColor
from reportlab.lib.utils import ImageReader
ROOT=Path(__file__).resolve().parents[1]
rows=json.loads((ROOT/'desktop/keys.json').read_text())
m={code:sym for row in rows for _,sym,code in row}
W,H=800,820
for name,src in [('CN',io.BytesIO(fitz.Font(fontname='cjk').buffer)),('EN','/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'),('B','/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'),('M','/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf')]:
    fm.registerFont(TTFont(name,src))
dest=ROOT/'desktop/Bailong-IPA-Guide.pdf'
pdf=canvas.Canvas(str(dest),pagesize=(W,H),pageCompression=1);pdf.setTitle('白珑音拼 · 键位与安装');pdf.setAuthor('白珑')
navy='#1F1D36';purple='#5C4095';mint='#97EAD4';ink='#231F39';muted='#625E79';aqua='#116758';vkey='#EAE2FF';key='#F0EFF7';white='#FFFFFF'
def box(x,y,w,h,fill,r=10):
    pdf.setFillColor(HexColor(fill));pdf.roundRect(x,H-y-h,w,h,r,fill=1,stroke=0)
def text(x,y,s,size=13,color=ink,font='CN',align='left'):
    pdf.setFillColor(HexColor(color));pdf.setFont(font,size)
    width=fm.stringWidth(s,font,size)
    if align=='center':x-=width/2
    elif align=='right':x-=width
    if x<8 or x+width>W-8:print('CHECK WIDTH:',x,width,s)
    pdf.drawString(x,H-y,s)
def top(num,name,lead):
    box(0,0,W,117,navy,0)
    text(34,29,'BAILONG   /   IPA   ·   0.1.0',11,mint,'M')
    text(766,29,'0'+str(num)+'   /   02',11,mint,'M','right')
    text(34,70,name,28,white)
    text(34,99,lead,14,'#E1DDF3')
def end(s):
    box(34,778,732,1,'#D9D5E7',0);text(35,802,s,11,muted);pdf.showPage()
top(1,'白珑音拼  /  音标键位卡','手机直接点大字音标；电脑按下方小写键码。含 x 的键码是先按 x、再按下一个键，不用同时按。')
text(35,145,'01   键盘布局',16,purple)
text(765,145,'前两排是元音，后三排是辅音。',12,muted,'CN','right')
for i,row in enumerate(rows):
    for j,(arp,sym,code) in enumerate(row):
        x=34+j*92;y=160+i*65;box(x,y,86,59,vkey if i<2 else key,9)
        text(x+43,y+27,sym,22,purple if i<2 else ink,'EN','center')
        text(x+43,y+48,code,13.5,aqua,'M','center')
text(35,511,'02   先拼这几组',16,purple)
for i,(sound,code,word) in enumerate([('k æ t','kat','cat'),('s iː','sxi','see / sea'),('ʃ ɪ p','xsip','ship'),('ʃ iː p','xsxip','sheep'),('r aɪ t','rxyt','right / write'),('h ə l oʊ','hqlxo','hello'),('t uː','txu','to / two / too'),('w ɜː r l d','wxrrld','world')]):
    x=34+(i%2)*372;y=525+(i//2)*39;box(x,y,360,33,'#F4F7F7',6)
    text(x+13,y+22,sound,14.5,ink,'EN');text(x+130,y+22,code,13,aqua,'M');text(x+219,y+22,word,13,ink,'B')
text(35,708,'03   拼读约定',16,purple)
text(35,735,'美式读音，不填重音。卷舌元音要拆开：先输元音，再输 r。教材中的短 e、长 i、长 u 对应下列键。',12,ink)
text(35,761,'/ɚ/ → ə + r       /ɝ/ → ɜː + r       /ɛ/ → e       /i/ → iː       /u/ → uː       /ɹ/ → r',14,muted,'EN')
end('紫色是元音，绿色是键码。键盘不会把音标交给目标应用，选词后才提交英语拼写。')
top(2,'启用输入法  /  手机和电脑','第一次建议先在普通记事本里试打。测试版不必替换你原来的键盘，随时可以切回。')
def section(y,num,title):
    box(34,y-17,30,22,purple,5);text(49,y-1,num,12,white,'B','center');text(74,y,title,17,purple)
def instruction(y,n,body):
    text(38,y,n,12,aqua,'M');text(68,y,body,13.2)
section(156,'A','Android 7.0 以上  /  独立键盘')
instruction(188,'01','安装 APK 后打开「白珑音拼」，不启用系统键盘也可以先在练习框选词。')
instruction(213,'02','点「启用键盘」进入系统设置，找到并打开「白珑音拼」。阅读系统提示，确认后返回。')
instruction(238,'03','点「切换输入法」选择白珑音拼。在任意普通文本框点 k、æ、t，再点 cat。')
instruction(263,'04','点候选只提交单词；「首选＋空格」同时补空格。左右滑动候选，看到「补全」还可以继续拼。')
instruction(288,'05','点「换」返回原键盘。系统标明的密码栏只提供切换；数字栏先显示数字键。')
box(34,307,732,48,'#EAF7F4',8)
text(48,327,'本机处理，不申请联网权限。键盘可以接触你输入的内容，只在核对来源和权限后启用。',12,aqua)
text(48,345,'如需移除，在系统键盘设置中禁用，再卸载应用。安装时无需关闭系统安全防护。',12,aqua)
section(396,'B','Windows  /  小狼毫 Rime 输入方案')
instruction(426,'01','在 rime.im 下载并安装小狼毫。解压电脑包，进入 rime 文件夹。')
instruction(451,'02','右键托盘小狼毫图标，打开「用户文件夹」；通常是 %APPDATA%\\Rime。')
instruction(476,'03','把 rime 内的两个 YAML 文件复制进去。不要覆盖你原有的 default.custom.yaml。')
instruction(501,'04','在「输入法设定」中保留旧方案并勾选「白珑音拼」，点击「重新部署」。')
instruction(526,'05','用 Win + 空格切到小狼毫，在文本框按 F4 或 Ctrl + 反引号选择「白珑音拼」。')
instruction(551,'06','如果只出现原字母，切到音拼状态。输入 sxi 后按 2 选 sea；空格选首项，再按空格分词。')
box(34,574,732,64,key,8)
text(48,599,'电脑端保留物理键帽，用小写字母作键码。预编辑区会显示音标。按 Esc 清空，减号和等号翻页。',12.5,ink)
text(48,622,'若设置面板里没有新方案，请看压缩包中的 01-安装说明.txt，按说明把方案加入现有列表。',12.5,ink)
section(680,'C','适用范围和检查')
text(35,709,'美式词典，按单词选取，不做长句预测。包含专有名词，注意候选大小写和同音词顺序。',13,ink)
text(35,733,'安卓已做模拟框架测试；电脑已在 librime 引擎验证。尚未在你的手机或 Windows 桌面实装。',13,ink)
text(35,757,'程序和词典来源可在源码包、Android 应用的许可页或电脑包 NOTICE.txt 中查看。',13,ink)
pdf.linkURL('https://rime.im/download/',(62,H-432,361,H-409),relative=0)
end('白珑音拼  ·  0.1.0  /  个人测试版     ·     单词输入    /    美式发音    /    离线反查')
pdf.save()
print(dest, dest.stat().st_size)
doc=fitz.open(dest)
for i,p in enumerate(doc):
    p.get_pixmap(matrix=fitz.Matrix(1,1)).save(str(ROOT.parent/'build'/('guide-'+str(i)+'.png')))
