package org.bailong.phonime;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.util.TypedValue;
import java.util.*;
import static org.bailong.phonime.Skin.*;

/** The same five-row IPA keyboard powers the system IME and the sandbox in the launcher. */
final class Board extends LinearLayout {
    private final Composer c;
    private final TextView preedit,clear,title;
    private final LinearLayout choices,pad;
    private final HorizontalScrollView scroll;
    private final Runnable switchIme;
    private final boolean compact;
    private final int rowHeight;
    private TextView shift,space,enter;
    private final List<TextView> letters=new ArrayList<>();
    private int mode=0; // IPA, alphabet or signs
    private boolean loading=true,failed=false,restricted=false;
    private String actionName="换行";
    private static final int FILL=LayoutParams.MATCH_PARENT,WRAP=LayoutParams.WRAP_CONTENT;
    private static final String[][] ALPHA={{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"z","x","c","v","b","n","m"},{"'","-","@","/","_",":","&","+"},{",",".","?","!","(",")",";","\""}};
    private static final String[][] SIGNS={{"1","2","3","4","5","6","7","8","9","0"},{"@","#","$","%","&","-","+","="},{"(",")","[","]","{","}","<",">"},{"/","\\","~","^","*","|","_","'"},{",",".","?","!",":",";","\"","`"}};

    Board(Context ctx,Composer.Sink sink,Runnable changeIme,boolean preview){
        super(ctx);c=new Composer(sink);switchIme=changeIme;
        int h=getResources().getConfiguration().screenHeightDp;
        compact=!preview&&h>0&&h<520;
        rowHeight=compact?Math.min(36,Math.max(27,(h-120)/6)):(h>780?48:44);
        setOrientation(VERTICAL);setBackgroundColor(PANEL);setPadding(d(3),d(3),d(3),d(5));
        LinearLayout top=line();
        title=text(ctx,"IPA",MINT,12,true);top.addView(title,new LayoutParams(d(42),FILL));
        preedit=text(ctx,"",INK,17,false);preedit.setSingleLine(true);preedit.setEllipsize(TextUtils.TruncateAt.START);
        preedit.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);preedit.setPadding(d(5),0,d(3),0);
        top.addView(preedit,new LayoutParams(0,FILL,1));
        clear=button(ctx,"清空",DIM,LOW,12,()->{c.clear();drawChoices();});clear.setContentDescription("清空当前拼读");
        top.addView(clear,new LayoutParams(d(54),FILL));addView(top,new LayoutParams(FILL,d(compact?26:34)));
        scroll=new HorizontalScrollView(ctx);scroll.setHorizontalScrollBarEnabled(false);
        choices=line();choices.setPadding(d(2),0,d(8),0);scroll.addView(choices,new FrameLayout.LayoutParams(WRAP,FILL));
        addView(scroll,new LayoutParams(FILL,d(compact?35:46)));
        pad=new LinearLayout(ctx);pad.setOrientation(VERTICAL);addView(pad,new LayoutParams(FILL,WRAP));
        buildPad();drawChoices();
        Dictionary.open(ctx,lex->{loading=false;failed=lex==null;c.setLexicon(lex);drawChoices();});
    }
    private int d(int n){return dp(getContext(),n);}
    private LinearLayout line(){LinearLayout l=new LinearLayout(getContext());l.setGravity(Gravity.CENTER_VERTICAL);l.setOrientation(HORIZONTAL);return l;}
    private TextView key(LinearLayout row,String label,int ink,int background,int size,float weight,Runnable action){
        TextView k=button(getContext(),label,ink,background,size,action);
        k.setTextSize(TypedValue.COMPLEX_UNIT_DIP,compact?Math.min(size,16):size);
        LayoutParams p=new LayoutParams(0,FILL,weight);int gap=d(compact?1:2);p.setMargins(gap,gap,gap,gap);
        row.addView(k,p);return k;
    }
    private LinearLayout addRow(){
        LinearLayout row=line();pad.addView(row,new LayoutParams(FILL,d(rowHeight)));return row;
    }
    private void setMode(int next){mode=next;c.clear();buildPad();drawChoices();}
    void reset(boolean password,boolean numeric,String enterLabel){
        restricted=password;mode=numeric?2:0;actionName=enterLabel;
        c.reset();buildPad();drawChoices();
    }
    void end(){c.reset();drawChoices();}
    private void buildPad(){
        pad.removeAllViews();letters.clear();shift=null;space=null;enter=null;
        if(restricted){
            LinearLayout row=addRow();key(row,"密码栏 · 切换系统键盘",BG,MINT,15,1,switchIme);return;
        }
        String[][] cells=mode==0?Keys.SYMBOLS:mode==1?ALPHA:SIGNS;
        for(int i=0;i<cells.length;++i){
            LinearLayout row=addRow();
            for(int j=0;j<cells[i].length;++j){
                final String label=cells[i][j];final String code=mode==0?Keys.CODES[i][j]:null;
                boolean vowel=mode==0&&i<2;
                TextView k=key(row,label,vowel?VIOLET:INK,vowel?VKEY:KEY,mode==0?20:18,1,()->{
                    if(code!=null)c.add(code);else c.literal(label);
                    drawChoices();
                });
                if(code!=null)k.setContentDescription("音标 "+label);
                else if(mode==1&&Character.isLetter(label.charAt(0))){k.setTag(label);letters.add(k);}
            }
        }
        LinearLayout bottom=addRow();
        key(bottom,mode==0?"ABC":"IPA",MINT,LOW,14,1.1f,()->setMode(mode==0?1:0)).setContentDescription("切换字母或音标，清空当前拼读");
        key(bottom,mode==2?"ABC":"123",DIM,LOW,14,1,()->setMode(mode==2?1:2)).setContentDescription("切换数字符号或字母，清空当前拼读");
        shift=key(bottom,"⇧",DIM,LOW,17,1f,()->{c.setCapital(c.capital()+1);drawChoices();});
        space=key(bottom,"空格",INK,KEY,14,2.55f,()->{c.space();drawChoices();});
        TextView back=key(bottom,"⌫",INK,LOW,19,1f,()->{c.backspace();drawChoices();});
        back.setContentDescription("删除一个音标或退格");
        back.setOnLongClickListener(v->{if(c.active()){c.clear();drawChoices();return true;}return false;});
        enter=key(bottom,actionName,BG,VIOLET,14,1.25f,()->{c.enter();drawChoices();});
        key(bottom,"换",MINT,LOW,14,.9f,switchIme).setContentDescription("选择系统输入法");
    }
    private void addToken(TextView t){
        t.setHorizontallyScrolling(false);t.setMaxLines(1);t.setTextAlignment(TEXT_ALIGNMENT_CENTER);
        t.setPadding(d(11),0,d(11),0);
        int w=Math.max(d(42),(int)Math.ceil(t.getPaint().measureText(t.getText().toString()))+d(26));
        LayoutParams p=new LayoutParams(w,FILL);
        p.setMargins(d(2),d(4),d(2),d(4));choices.addView(t,p);
    }
    private void drawChoices(){
        Context ctx=getContext();choices.removeAllViews();scroll.scrollTo(0,0);
        title.setText(restricted?"":mode==0?"IPA":mode==1?"ABC":"123");
        clear.setVisibility(c.active()?VISIBLE:INVISIBLE);
        if(restricted){preedit.setText("此处不采集密码");scroll.setVisibility(GONE);return;}
        scroll.setVisibility(VISIBLE);
        shift.setText(c.capital()==0?"⇧":c.capital()==1?"Aa":"AA");
        shift.setTextColor(c.capital()==0?DIM:MINT);
        shift.setContentDescription(c.capital()==0?"小写，点按切换首字母大写":c.capital()==1?"首字母大写，点按切换全大写":"全大写，点按切换小写");
        for(TextView letter:letters)letter.setText(c.casing((String)letter.getTag()));
        space.setText(c.active()?"首选＋空格":"空格");enter.setText(c.active()?"选词":actionName);
        if(!c.active()){
            preedit.setTextColor(failed?WARN:DIM);
            preedit.setTextSize(TypedValue.COMPLEX_UNIT_DIP,13);
            preedit.setText(mode!=0?"直接输入":failed?"词典载入失败，请重开键盘":loading?"正在打开离线词典…":"点音标拼读  ·  试试 k  æ  t");
            for(final String symbol:new String[]{",",".","?","!","'","-","@",":","/","(" ,")"}){
                TextView b=button(ctx,symbol,DIM,LOW,16,()->{c.literal(symbol);drawChoices();});b.setMinWidth(d(42));addToken(b);
            }
        }else{
            preedit.setTextColor(MINT);preedit.setTextSize(TypedValue.COMPLEX_UNIT_DIP,19);preedit.setText("/"+c.display()+"/");
            if(c.results().isEmpty())addToken(text(ctx,loading?"载入中…":failed?"词典不可用":"未匹配 · 退格修改或切 ABC",WARN,13,false));
            boolean completion=false;
            for(int i=0;i<c.results().size();i++){
                final int index=i;Lexicon.Match m=c.results().get(i);
                if(!m.exact&&!completion){completion=true;addToken(text(ctx,"补全 ›",DIM,12,false));}
                TextView b=button(ctx,c.casing(m.word),m.exact?(i==0?BG:INK):DIM,m.exact?(i==0?MINT:VKEY):LOW,16,()->{c.choose(index,false);drawChoices();});
                b.setContentDescription((m.exact?"候选 ":"补全 ")+c.casing(m.word));addToken(b);
            }
        }
    }
}
