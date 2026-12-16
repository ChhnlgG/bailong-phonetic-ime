package org.bailong.phonime;
import android.app.*;
import android.content.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import static org.bailong.phonime.Skin.*;

/** In-app practice works before the keyboard is enabled. Only the two explicit
 * system buttons leave this activity. Practice text is intentionally volatile. */
public final class MainActivity extends Activity {
    private static final int FILL=-1,WRAP=-2;
    private LinearLayout column;
    private TextView status,example;
    private Board board;
    private final StringBuilder buffer=new StringBuilder();
    private int d(int n){return dp(this,n);}
    private void add(View v,int h,int top){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(FILL,h<0?h:d(h));p.topMargin=d(top);column.addView(v,p);
    }
    private TextView headline(String s,int size,int color,boolean bold,int top){
        TextView t=text(this,s,color,size,bold);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);t.setLineSpacing(d(3),1);
        add(t,WRAP,top);return t;
    }
    private InputMethodManager imm(){return (InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);}
    private void choose(){imm().showInputMethodPicker();}
    private void enable(){
        try{startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));}
        catch(ActivityNotFoundException ex){Toast.makeText(this,"请在系统设置搜索「管理键盘」，开启白珑音拼",Toast.LENGTH_LONG).show();}
    }
    private void showText(){example.setText(buffer.toString());}
    private TextView inside(LinearLayout card,String title,int size,int color,boolean bold,int top){
        TextView t=text(this,title,color,size,bold);t.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(FILL,WRAP);p.topMargin=d(top);
        card.addView(t,p);return t;
    }
    private LinearLayout panel(int tint,int corner,int padx,int pady){
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(d(padx),d(pady),d(padx),d(pady));
        card.setBackground(shape(this,tint,corner,LINE));
        return card;
    }
    private void about(){
        StringBuilder b=new StringBuilder();
        try{
            for(String path:new String[]{"NOTICE.txt","LICENSE-DATA.txt","CONTEXT-NOTICE.md"}){
                try(BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open(path),StandardCharsets.UTF_8))){
                    for(String line;(line=r.readLine())!=null;)b.append(line).append('\n');
                }
            }
        }catch(IOException e){b.append("未能打开许可文件。");}
        new AlertDialog.Builder(this).setTitle("离线词典与许可").setMessage(b).setPositiveButton("关闭",null).show();
    }
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);ScrollView page=new ScrollView(this);page.setBackgroundColor(BG);page.setFillViewport(true);page.setVerticalScrollBarEnabled(false);
        if(Build.VERSION.SDK_INT>=23)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR| (Build.VERSION.SDK_INT>=26?View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
        if(Build.VERSION.SDK_INT>=35)page.setOnApplyWindowInsetsListener((v,b)->{
            v.setPadding(b.getSystemWindowInsetLeft(),b.getSystemWindowInsetTop(),b.getSystemWindowInsetRight(),b.getSystemWindowInsetBottom());return b;});
        column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);column.setPadding(d(12),d(13),d(12),d(25));
        page.addView(column,new ScrollView.LayoutParams(FILL,WRAP));
        LinearLayout identity=panel(PANEL,24,15,13);identity.setBackground(hero(this));
        LinearLayout spread=new LinearLayout(this);spread.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout print=new LinearLayout(this);print.setOrientation(LinearLayout.VERTICAL);
        spread.addView(print,new LinearLayout.LayoutParams(0,WRAP,1));
        TextView id=inside(print,"BAILONG   /   0.2.3",11,VIOLET,true,1);
        id.setLetterSpacing(.085f);
        TextView name=inside(print,"白珑音拼",32,INK,true,5);if(Build.VERSION.SDK_INT>=28)name.setAccessibilityHeading(true);
        inside(print,"按读音，打英文。",15,DIM,false,6);
        ImageView figure=new ImageView(this);
        figure.setScaleType(ImageView.ScaleType.FIT_CENTER);figure.setBackground(shape(this,0x00ffffff,16));figure.setClipToOutline(true);figure.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int res=stickerId(this);if(res!=0)figure.setImageResource(res);
        spread.addView(figure,new LinearLayout.LayoutParams(d(94),d(89)));
        identity.addView(spread,new LinearLayout.LayoutParams(FILL,WRAP));
        add(identity,WRAP,0);

        LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);add(controls,46,11);
        TextView start=button(this,"启用键盘",0xffffffff,0xff6d58a1,15,this::enable);
        start.setContentDescription("打开 Android 设置，启用白珑音拼键盘");
        TextView swap=button(this,"切换输入法",INK,CTRL,15,this::choose);
        swap.setContentDescription("打开系统输入法选择器");
        controls.addView(start,new LinearLayout.LayoutParams(0,FILL,1));
        LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,FILL,1);b.leftMargin=d(8);controls.addView(swap,b);
        status=headline("可离线试打",12,DIM,false,7);

        LinearLayout trialLabel=new LinearLayout(this);trialLabel.setGravity(Gravity.CENTER_VERTICAL);
        TextView t=text(this,"直接试打",INK,19,true);t.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);if(Build.VERSION.SDK_INT>=28)t.setAccessibilityHeading(true);
        trialLabel.addView(t,new LinearLayout.LayoutParams(0,d(29),1));
        TextView hint=text(this,"无需先启用键盘",MINT,11,true);
        hint.setBackground(shape(this,GREEN_TILE,8));
        trialLabel.addView(hint,new LinearLayout.LayoutParams(d(103),d(25)));
        add(trialLabel,WRAP,13);

        LinearLayout result=panel(LOW,13,12,8);
        TextView resLabel=inside(result,"已选英文",11,VIOLET,true,0);
        resLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        example=inside(result,"",21,INK,true,4);
        example.setHint("选词后显示英文");
        example.setTag("practice-result");
        example.setHintTextColor(DIM);
        example.setSingleLine(true);example.setEllipsize(android.text.TextUtils.TruncateAt.START);
        example.setTextIsSelectable(true);
        example.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(result,WRAP,5);
        board=new Board(this,new Composer.Sink(){
            public void put(String s){buffer.append(s);showText();}
            public void backward(){
                if(buffer.length()>0){buffer.deleteCharAt(buffer.length()-1);showText();}
            }
            public void enter(){buffer.append(' ');showText();}
        },this::choose,true,cb->cb.accept(ContextModel.previous(buffer)));
        add(board,WRAP,7);
        add(button(this,"重新试打",VIOLET,CTRL,14,()->{buffer.setLength(0);showText();board.reset(false,false,"完成");}),44,8);

        TextView privacy=headline("隐私",19,INK,true,17);if(Build.VERSION.SDK_INT>=28)privacy.setAccessibilityHeading(true);
        headline("不联网、不读剪贴板、不存输入历史。语境可关；系统标明的密码框请切回常用输入法。",14,DIM,false,5);
        add(button(this,"词典来源与开源许可",DIM,PANEL,13,this::about),44,11);
        setContentView(page);
    }
    @Override protected void onResume(){
        super.onResume();boolean enabled=false;
        for(InputMethodInfo info:imm().getEnabledInputMethodList())if(info.getPackageName().equals(getPackageName()))enabled=true;
        status.setText(enabled?"系统键盘已启用 · 可在别处切换使用":"系统键盘未启用 · 不影响在这里试打");
    }
}
