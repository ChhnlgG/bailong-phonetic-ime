package org.bailong.phonime;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.util.TypedValue;
import java.util.*;
import static org.bailong.phonime.Skin.*;

/** The same five-row IPA keyboard powers the system IME and the sandbox in the launcher. */
final class Board extends LinearLayout {
    private final Composer c;
    private final TextView preedit,fuzzyControl,contextControl,stickers,idleNote;
    private final TextView submitHint;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Runnable dismissHint=this::clearSubmitHint;
    private final Bitmap portrait;
    private final int idleHeight,inputHeight;
    private final ImageView mascot;
    private final LinearLayout inputTop;
    private final FrameLayout header;
    private final KeyboardVeil veil;
    private final LinearLayout choices,pad,tools;
    private final HorizontalScrollView scroll;
    private final Runnable switchIme;
    interface ContextSource { void previous(java.util.function.Consumer<String[]> callback); }
    private final ContextSource contextSource;
    private final SharedPreferences toggles;
    private boolean contextAllowed=true;
    private int contextGeneration=0;
    private final boolean compact;
    private boolean decorated;
    private final int rowHeight;
    private TextView shift;
    private StickerKey space,enter;
    private final List<TextView> letters=new ArrayList<>();
    private int mode=0; // IPA, alphabet or signs
    private boolean loading=true,failed=false,restricted=false;
    private String actionName="换行";
    private static final int FILL=LayoutParams.MATCH_PARENT,WRAP=LayoutParams.WRAP_CONTENT;
    private static final String[][] ALPHA={{"q","w","e","r","t","y","u","i","o","p"},{"a","s","d","f","g","h","j","k","l"},{"z","x","c","v","b","n","m"},{"'","-","@","/","_",":","&","+"},{",",".","?","!","(",")",";","\""}};
    private static final String[][] SIGNS={{"1","2","3","4","5","6","7","8","9","0"},{"@","#","$","%","&","-","+","="},{"(",")","[","]","{","}","<",">"},{"/","\\","~","^","*","|","_","'"},{",",".","?","!",":",";","\"","`"}};

    Board(Context ctx,Composer.Sink sink,Runnable changeIme,boolean preview,ContextSource contextSource){
        super(ctx);c=new Composer(sink);switchIme=changeIme;
        this.contextSource=contextSource;
        toggles=ctx.getSharedPreferences("ranking",Context.MODE_PRIVATE);
        c.fuzzy(toggles.getBoolean("fuzzy",true));
        c.contextual(toggles.getBoolean("context",true));
        int h=getResources().getConfiguration().screenHeightDp;
        compact=h>0&&h<520;
        decorated=toggles.getBoolean("bailong_stamp",true);
        rowHeight=compact?Math.min(36,Math.max(23,(h-129)/6)):(h>660?43:41);
        final int topHeight=compact?23:26, menuHeight=compact?35:43, stripHeight=topHeight+menuHeight;
        idleHeight=d(menuHeight+7);inputHeight=d(stripHeight+7);
        setOrientation(VERTICAL);setPadding(d(4),d(3),d(4),d(5));
        veil=new KeyboardVeil(ctx,d(stripHeight+4));setBackground(veil);
        header=new FrameLayout(ctx);addView(header,new LayoutParams(FILL,idleHeight));

        inputTop=new LinearLayout(ctx);inputTop.setOrientation(VERTICAL);
        header.addView(inputTop,new FrameLayout.LayoutParams(FILL,d(stripHeight)));
        LinearLayout top=line();inputTop.addView(top,new LayoutParams(FILL,d(topHeight)));
        preedit=text(ctx,"",INK,18,true);preedit.setSingleLine(true);preedit.setHorizontallyScrolling(false);
        preedit.setEllipsize(TextUtils.TruncateAt.START);
        preedit.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);preedit.setPadding(d(13),0,d(6),0);
        top.addView(preedit,new LayoutParams(0,FILL,1));
        submitHint=text(ctx,"",MINT_INK,13,false);
        submitHint.setTextSize(TypedValue.COMPLEX_UNIT_DIP,compact?12:13);
        submitHint.setSingleLine(true);submitHint.setHorizontallyScrolling(false);
        submitHint.setPadding(d(6),0,d(10),0);
        submitHint.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        submitHint.setVisibility(GONE);top.addView(submitHint,new LayoutParams(WRAP,FILL));

        scroll=new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);scroll.setClipToPadding(false);
        choices=line();choices.setPadding(d(1),0,d(5),0);scroll.addView(choices,new FrameLayout.LayoutParams(WRAP,FILL));
        inputTop.addView(scroll,new LayoutParams(FILL,d(menuHeight)));

        LinearLayout idleCol=new LinearLayout(ctx);idleCol.setId(android.R.id.custom);
        idleCol.setOrientation(VERTICAL);header.addView(idleCol,new FrameLayout.LayoutParams(FILL,WRAP));
        tools=line();idleCol.addView(tools,new LayoutParams(FILL,d(menuHeight)));
        mascot=new ImageView(ctx);
        int art=stickerId(ctx);
        portrait=art==0?null:BitmapFactory.decodeResource(ctx.getResources(),art);
        if(portrait!=null)mascot.setImageBitmap(portrait);
        mascot.setScaleType(ImageView.ScaleType.FIT_CENTER);mascot.setBackground(shape(ctx,0x00ffffff,13));mascot.setClipToOutline(true);
        mascot.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        LayoutParams stamp=new LayoutParams(d(compact?37:47),FILL);stamp.setMargins(d(3),0,d(4),0);
        tools.addView(mascot,stamp);
        fuzzyControl=button(ctx,"模糊：开",DIM,0,13,()->{
            c.fuzzy(!c.fuzzy());toggles.edit().putBoolean("fuzzy",c.fuzzy()).apply();drawChoices();
        });addTool(fuzzyControl);
        contextControl=button(ctx,"语境：开",DIM,0,13,()->{
            if(!contextAllowed)return;
            c.contextual(!c.contextual());toggles.edit().putBoolean("context",c.contextual()).apply();
            contextGeneration++;if(c.active()&&c.contextual())requestContext();drawChoices();
        });addTool(contextControl);
        stickers=button(ctx,"贴纸：开",DIM,0,13,()->{
            decorated=!decorated;toggles.edit().putBoolean("bailong_stamp",decorated).apply();drawChoices();
        });addTool(stickers);
        idleNote=text(ctx,"",DIM,12,false);
        idleNote.setTag("idle-note");idleNote.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        idleNote.setPadding(d(12),0,d(6),0);
        idleCol.addView(idleNote,new LayoutParams(FILL,d(topHeight)));
        pad=new LinearLayout(ctx);pad.setOrientation(VERTICAL);addView(pad,new LayoutParams(FILL,WRAP));
        buildPad();drawChoices();
        Dictionary.open(ctx,lex->{loading=false;failed=lex==null;c.setLexicon(lex);drawChoices();});
    }
    private int d(int n){return dp(getContext(),n);}
    private LinearLayout line(){LinearLayout l=new LinearLayout(getContext());l.setGravity(Gravity.CENTER_VERTICAL);l.setOrientation(HORIZONTAL);return l;}
    private void addTool(TextView b){
        LayoutParams p=new LayoutParams(0,FILL,1);p.setMargins(d(1),d(1),d(1),d(2));tools.addView(b,p);
        b.setTextSize(TypedValue.COMPLEX_UNIT_DIP,compact?11:13);
    }
    private void toggleAppearance(TextView b,String caption,boolean active,boolean available){
        b.setText(caption+(available?(active?"：开":"：关"):"：受限"));
        b.setEnabled(available);
        b.setBackground(ripple(getContext(),active&&available?GREEN_TILE:0,0,10));
        b.setTextColor(active&&available?VIOLET:DIM);
        b.setSelected(active&&available);
    }
    private TextView key(LinearLayout row,String label,int ink,int background,int size,float weight,Runnable action){
        TextView k=button(getContext(),label,ink,background,size,action);
        k.setTextSize(TypedValue.COMPLEX_UNIT_DIP,compact?Math.min(size,16):size);
        LayoutParams p=new LayoutParams(0,FILL,weight);int gap=d(1);p.setMargins(gap,gap,gap,gap);
        row.addView(k,p);return k;
    }
    private LinearLayout addRow(){
        LinearLayout row=line();pad.addView(row,new LayoutParams(FILL,d(rowHeight)));return row;
    }
    private void setMode(int next){mode=next;contextGeneration++;c.clear();buildPad();drawChoices();}
    private void requestContext(){
        if(!contextAllowed||!c.contextual()||contextSource==null)return;
        int generation=++contextGeneration;
        contextSource.previous(result->{
            if(generation==contextGeneration&&c.active()&&contextAllowed&&c.contextual()){
                // A late context response is not a new keystroke.
                c.left(result);drawChoices(true);
            }
        });
    }
    void setContextAllowed(boolean allowed){
        contextGeneration++;
        contextAllowed=allowed;
        c.contextual(allowed&&toggles.getBoolean("context",true));
        drawChoices();
    }
    void reset(boolean password,boolean numeric,String enterLabel){
        contextGeneration++;restricted=password;mode=numeric?2:0;actionName=enterLabel;
        c.reset();buildPad();drawChoices();
    }
    void end(){contextGeneration++;c.reset();drawChoices();}
    private void buildPad(){
        pad.removeAllViews();letters.clear();shift=null;space=null;enter=null;
        if(restricted){
            LinearLayout row=addRow();key(row,"密码栏 · 切换系统键盘",MINT_INK,GREEN_TILE,15,1,switchIme);return;
        }
        String[][] cells=mode==0?Keys.SYMBOLS:mode==1?ALPHA:SIGNS;
        for(int i=0;i<cells.length;++i){
            LinearLayout row=addRow();
            for(int j=0;j<cells[i].length;++j){
                final String label=cells[i][j];final String code=mode==0?Keys.CODES[i][j]:null;
                boolean vowel=mode==0&&i<2;
                TextView k=key(row,label,vowel?VIOLET:INK,0,mode==0?22:18,1,()->{
                    if(code!=null){boolean start=!c.active();c.add(code);if(start)requestContext();}else c.literal(label);
                    drawChoices();
                });
                if(code!=null)k.setContentDescription("音标 "+label);
                else if(mode==1&&Character.isLetter(label.charAt(0))){k.setTag(label);letters.add(k);}
            }
        }
        LinearLayout bottom=addRow();
        key(bottom,mode==0?"ABC":"ə",MINT,LOW,15,1.1f,()->setMode(mode==0?1:0)).setContentDescription(mode==0?"切换到字母键盘，清空当前拼读":"返回音标键盘");
        key(bottom,mode==2?"ABC":"123",DIM,LOW,14,1,()->setMode(mode==2?1:2)).setContentDescription("切换数字符号或字母，清空当前拼读");
        shift=key(bottom,"⇧",DIM,LOW,17,1f,()->{c.setCapital(c.capital()+1);drawChoices();});
        space=stickerKey(bottom,true,2.55f,()->submit(true));
        // Consume the hold even at the start or after the last allowed boundary.
        // Returning true prevents the ordinary click from submitting the first word on release.
        space.setOnLongClickListener(v->{
            if(mode==0&&c.active()){c.addBoundary();drawChoices();}
            return true;
        });
        TextView back=key(bottom,"⌫",INK,LOW,19,1f,()->{c.backspace();drawChoices();});
        back.setContentDescription("删除一个音标或退格");
        back.setOnLongClickListener(v->{if(c.active()){contextGeneration++;c.clear();drawChoices();return true;}return false;});
        enter=stickerKey(bottom,false,1.25f,()->submit(false));
        key(bottom,"换",MINT,LOW,14,.9f,switchIme).setContentDescription("选择系统输入法");
    }
    private void submit(boolean addSpace){
        if(restricted)return;
        if(addSpace)c.space();else c.enter();
        // Only a refused commit leaves a composition. Keep its candidates and scroll position.
        if(!c.active()){drawChoices();return;}
        if(!contextAllowed||mode!=0)return;
        main.removeCallbacks(dismissHint);
        submitHint.setText(blockedReason());
        submitHint.setVisibility(VISIBLE);
        main.postDelayed(dismissHint,1800);
    }
    private String blockedReason(){
        if(loading)return "正在打开词典…";
        if(failed)return "词典不可用";
        return c.needsExplicitChoice()?"近音，请点选":"没找到，试试退一音";
    }
    private void clearSubmitHint(){
        if(submitHint.getVisibility()!=VISIBLE)return;
        main.removeCallbacks(dismissHint);
        submitHint.setVisibility(GONE);
    }
    @Override protected void onDetachedFromWindow(){
        clearSubmitHint();super.onDetachedFromWindow();
    }
    private StickerKey stickerKey(LinearLayout row,boolean isSpace,float weight,Runnable action){
        StickerKey key=new StickerKey(getContext(),portrait,isSpace,action);
        LayoutParams p=new LayoutParams(0,FILL,weight);
        int g=d(1);p.setMargins(g,g,g,g);row.addView(key,p);return key;
    }
    private static String actionGlyph(String name){
        switch(name){
            case "搜索": return "⌕";
            case "完成": return "✓";
            case "发送": return "➤";
            case "前往": case "下项": return "→";
            case "上项": return "←";
            default: return "↵";
        }
    }
    private void addCandidate(final int i,Lexicon.Match m){
        Context ctx=getContext();
        String word=c.casing(m.word);
        boolean first=i==0&&m.exact,near=m.kind==Lexicon.Match.Kind.FUZZY;
        int fill=first?VKEY:0;
        int wordSize=compact?16:18;
        TextView b=button(ctx,word,first?MINT_INK:INK,fill,wordSize,()->{c.choose(i,false);drawChoices();});
        b.setTag("candidate:"+word);
        b.setContentDescription((m.exact?"候选 ":near?"近音 ":"补全 ")+word);
        b.setSelected(first);
        b.setTypeface(Typeface.create(first?"sans-serif-medium":"sans-serif",Typeface.NORMAL));
        b.setTextSize(TypedValue.COMPLEX_UNIT_DIP,wordSize);
        b.setPadding(d(10),0,d(10),0);
        b.setBackground(ripple(ctx,fill,0,11));
        float wordWidth=b.getPaint().measureText(word);
        final int w=Math.max(d(first?71:53),(int)Math.ceil(wordWidth)+d(24));
        LayoutParams p=new LayoutParams(w,FILL);p.setMargins(d(1),d(2),d(3),d(3));choices.addView(b,p);
    }
    private void drawChoices(){drawChoices(false);}
    private void drawChoices(boolean keepHint){
        if(!keepHint)clearSubmitHint();
        Context ctx=getContext();choices.removeAllViews();scroll.scrollTo(0,0);
        boolean phonetic=mode==0&&!restricted,typing=phonetic&&c.active();
        View idle=header.findViewById(android.R.id.custom);
        inputTop.setVisibility(typing||restricted?VISIBLE:GONE);
        idle.setVisibility(phonetic&&!typing?VISIBLE:GONE);
        int h=restricted?d(32):typing?inputHeight:phonetic?idleHeight+(loading||failed?d(21):0):d(10);
        if(header.getLayoutParams().height!=h){
            header.getLayoutParams().height=h;header.requestLayout();
        }
        veil.strip(h-d(3));
        toggleAppearance(fuzzyControl,"模糊",c.fuzzy(),phonetic);
        toggleAppearance(contextControl,"语境",c.contextual(),phonetic&&contextAllowed);
        toggleAppearance(stickers,"贴纸",decorated,!restricted);
        mascot.setVisibility(decorated?VISIBLE:GONE);
        fuzzyControl.setContentDescription(c.fuzzy()?"模糊候选已开":"模糊候选已关");
        contextControl.setContentDescription(!contextAllowed?"本字段不能读取语境":c.contextual()?"语境排序已开":"语境排序已关");
        stickers.setContentDescription(decorated?"白珑贴纸已开":"白珑贴纸已关");
        if(restricted){preedit.setText("系统密码栏 · 不读取语境");preedit.setContentDescription(null);scroll.setVisibility(GONE);return;}
        scroll.setVisibility(VISIBLE);
        shift.setText(c.capital()==0?"⇧":c.capital()==1?"Aa":"AA");
        shift.setTextColor(c.capital()==0?DIM:VIOLET);
        shift.setContentDescription(c.capital()==0?"小写，点按切换首字母大写":c.capital()==1?"首字母大写，点按切换全大写":"全大写，点按切换小写");
        for(TextView letter:letters)letter.setText(c.casing((String)letter.getTag()));
        boolean hasChoices=!c.results().isEmpty();
        boolean confirm=!typing||(hasChoices&&!c.needsExplicitChoice());
        space.state("␣",decorated,confirm);
        enter.state(typing?"↵":actionGlyph(actionName),decorated,confirm);
        if(keepHint&&submitHint.getVisibility()==VISIBLE&&
           (confirm||!blockedReason().contentEquals(submitHint.getText())))clearSubmitHint();
        space.setContentDescription(!typing?"空格":!confirm?
            "不会自动上屏；"+blockedReason()+"；长按空格分词":"提交第一候选并加空格；长按空格分词");
        enter.setContentDescription(!typing?actionName:!confirm?"不会自动上屏；"+blockedReason():"提交第一候选，不加空格");
        idleNote.setVisibility(loading||failed?VISIBLE:GONE);
        idleNote.setTextColor(failed?WARN:DIM);
        idleNote.setText(failed?"词典不可用":loading?"正在打开离线词典…":"");
        if(!typing){preedit.setText("");preedit.setContentDescription(null);}
        if(typing){
            preedit.setTextColor(VIOLET);preedit.setTextSize(TypedValue.COMPLEX_UNIT_DIP,compact?16:19);preedit.setText("/"+c.display()+"/");
            preedit.setContentDescription("当前拼读 "+c.display()+(contextAllowed?"":"；本字段不能读取语境"));
            if(!hasChoices){
                TextView status=text(ctx,loading?"…":failed?"!":"—",DIM,16,false);
                status.setContentDescription(loading?"正在读取词典":failed?"词典不可用":"没有匹配的候选");
                LayoutParams slot=new LayoutParams(d(43),FILL);choices.addView(status,slot);
            }
            for(int i=0;i<c.results().size();i++)addCandidate(i,c.results().get(i));
        }
    }
}
