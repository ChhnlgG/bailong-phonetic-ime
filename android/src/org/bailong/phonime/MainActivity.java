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
    private void about(){
        StringBuilder b=new StringBuilder();
        try{
            for(String path:new String[]{"NOTICE.txt","LICENSE-DATA.txt"}){
                try(BufferedReader r=new BufferedReader(new InputStreamReader(getAssets().open(path),StandardCharsets.UTF_8))){
                    for(String line;(line=r.readLine())!=null;)b.append(line).append('\n');
                }
            }
        }catch(IOException e){b.append("未能打开许可文件。");}
        new AlertDialog.Builder(this).setTitle("离线词典与许可").setMessage(b).setPositiveButton("关闭",null).show();
    }
    @Override protected void onCreate(Bundle state){
        super.onCreate(state);ScrollView page=new ScrollView(this);page.setBackgroundColor(BG);page.setFillViewport(true);
        if(Build.VERSION.SDK_INT>=35)page.setOnApplyWindowInsetsListener((v,b)->{
            v.setPadding(b.getSystemWindowInsetLeft(),b.getSystemWindowInsetTop(),b.getSystemWindowInsetRight(),b.getSystemWindowInsetBottom());return b;});
        column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);column.setPadding(d(10),d(17),d(10),d(26));
        page.addView(column,new ScrollView.LayoutParams(FILL,WRAP));
        headline("白珑音拼",25,INK,true,0);
        status=headline("英语 · 美式读音 · 本地词典",13,MINT,false,5);
        LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);add(controls,46,14);
        TextView start=button(this,"1   启用键盘",BG,VIOLET,15,this::enable);
        TextView swap=button(this,"2   切换输入法",INK,VKEY,15,this::choose);
        controls.addView(start,new LinearLayout.LayoutParams(0,FILL,1));
        LinearLayout.LayoutParams b=new LinearLayout.LayoutParams(0,FILL,1);b.leftMargin=d(8);controls.addView(swap,b);
        headline("先在这里试打，不用授权",17,INK,true,17);
        headline("点 s → iː → sea，或用 k → æ → t 拼出 cat。",13,DIM,false,5);
        example=text(this,"",INK,20,false);example.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
        example.setHint("选中的英文会出现在这里");example.setHintTextColor(0xffaaa5be);
        example.setBackground(shape(this,LOW,12));example.setPadding(d(14),d(8),d(9),d(8));
        example.setSingleLine(true);example.setEllipsize(android.text.TextUtils.TruncateAt.START);example.setTextIsSelectable(true);
        add(example,55,10);
        board=new Board(this,new Composer.Sink(){
            public void put(String s){buffer.append(s);showText();}
            public void backward(){
                if(buffer.length()>0){buffer.deleteCharAt(buffer.length()-1);showText();}
            }
            public void enter(){buffer.append(' ');showText();}
        },this::choose,true);
        add(board,WRAP,8);
        add(button(this,"重新试打",VIOLET,LOW,14,()->{buffer.setLength(0);showText();board.reset(false,false,"完成");}),42,8);
        headline("怎么拼",18,INK,true,18);
        headline("浅紫键是元音。按读音从左到右拼，不用输重音。/ɜːr/ 用 ɜː 和 r 两键，/ər/ 用 ə 和 r。",14,DIM,false,8);
        headline("点候选只上屏单词；「首选＋空格」会一起补空格。向左滑动词条看更多；「补全」后面是可能还没拼完的词。",14,DIM,false,8);
        headline("⇧ 切换首字母或全大写。⌫ 每次退一个音标，长按清空拼读。「换」可随时切回常用键盘。",14,DIM,false,8);
        headline("隐私与范围",18,INK,true,18);
        headline("不需要联网，不读取剪贴板，不保存输入历史。系统标明的密码框请切回常用键盘。此版本按词选取，含专有名词；英式读法和未收录词可能没有匹配。",14,DIM,false,8);
        add(button(this,"词典来源与开源许可    ·    0.1.0",DIM,PANEL,13,this::about),44,14);
        setContentView(page);
    }
    @Override protected void onResume(){
        super.onResume();boolean enabled=false;
        for(InputMethodInfo info:imm().getEnabledInputMethodList())if(info.getPackageName().equals(getPackageName()))enabled=true;
        status.setText(enabled?"已启用  ·  美式音标  ·  本地词典":"未启用  ·  美式音标  ·  可离线试打");
    }
}
