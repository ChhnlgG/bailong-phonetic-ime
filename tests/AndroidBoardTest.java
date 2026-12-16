package org.bailong.phonime;
import static org.junit.Assert.*;
import org.robolectric.shadows.ShadowLooper;
import java.lang.reflect.*;
import java.util.*;
import android.app.*;
import android.os.Looper;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk={29,35},qualifiers="w360dp-h780dp-xhdpi")
public class AndroidBoardTest {
  static View find(View root,String text){
    if(root.getVisibility()!=View.VISIBLE)return null;
    if(root instanceof TextView&&(((TextView)root).getText().toString().equals(text)||("candidate:"+text).equals(root.getTag()))&&root.getVisibility()==View.VISIBLE)return root;
    if(root instanceof ViewGroup){ViewGroup g=(ViewGroup)root;for(int i=0;i<g.getChildCount();++i){View v=find(g.getChildAt(i),text);if(v!=null)return v;}}
    return null;
  }
  static View desc(View root,String text){
    if(text.contentEquals(root.getContentDescription()==null?"":root.getContentDescription()))return root;
    if(root instanceof ViewGroup){ViewGroup g=(ViewGroup)root;for(int i=0;i<g.getChildCount();++i){View v=desc(g.getChildAt(i),text);if(v!=null)return v;}}
    return null;
  }
  static void tap(View v,String text){View b=find(v,text);assertNotNull("Missing "+text,b);assertTrue("Not clickable "+text,b.performClick());}
  static void waitReady(View root)throws Exception{
    for(int i=0;i<200&&find(root,"正在打开离线词典…")!=null;i++){
      Thread.sleep(10);ShadowLooper.idleMainLooper();}
    assertNull("missing assets",find(root,"词典不可用"));
    assertNull("dictionary still loading",find(root,"正在打开离线词典…"));
  }
  @Test public void launcher()throws Exception{
    try(org.robolectric.android.controller.ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class).setup()){
      View view=ctrl.get().getWindow().getDecorView();waitReady(view);
      tap(view,"s");tap(view,"iː");tap(view,"sea");assertNotNull(find(view,"sea"));
      tap(view,"重新试打");assertNull(find(view,"sea"));
      tap(view,"k");tap(view,"æ");tap(view,"t");tap(view,"cat");assertNotNull(find(view,"cat"));
    }
  }
  @Test public void systemKeyboard()throws Exception{
    PhoneticIME service=Robolectric.buildService(PhoneticIME.class).create().get();
    Board b=(Board)service.onCreateInputView();
    StringBuilder output=new StringBuilder();
    InputConnection ic=new BaseInputConnection(b,true){
        @Override public boolean commitText(CharSequence text,int pos){assertEquals(1,pos);output.append(text);return true;}
        @Override public boolean sendKeyEvent(KeyEvent e){if(e.getKeyCode()==KeyEvent.KEYCODE_DEL&&e.getAction()==KeyEvent.ACTION_DOWN&&output.length()>0)output.deleteCharAt(output.length()-1);return true;}
    };
    ReflectionHelpers.setField(service,"mStartedInputConnection",ic);
    assertEquals(ic,service.getCurrentInputConnection());
    EditorInfo info=new EditorInfo();info.inputType=InputType.TYPE_CLASS_TEXT;service.onStartInput(info,false);
    waitReady(b);
    b.measure(View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1400,View.MeasureSpec.AT_MOST));
    b.layout(0,0,b.getMeasuredWidth(),b.getMeasuredHeight());
    assertTrue("unexpected portrait keyboard height",b.getHeight()<800&&b.getHeight()>480);
    for(String [] row:Keys.SYMBOLS)for(String label:row){
      TextView key=(TextView)desc(b,"音标 "+label);assertNotNull(label,key);assertTrue(label,key.getWidth()>=70);
      assertTrue("label clipped: "+label,key.getPaint().measureText(label)<key.getWidth());
    }
    tap(b,"s");tap(b,"iː");assertNotNull(find(b,"/siː/"));assertEquals("",output.toString());
    tap(b,"sea");assertEquals("sea",output.toString());tap(b,"␣");
    tap(b,"ʃ");tap(b,"iː");tap(b,"⌫");assertNotNull(find(b,"/ʃ/"));tap(b,"ɪ");tap(b,"p");tap(b,"␣");assertEquals("sea ship ",output.toString());
    tap(b,"⌫");assertEquals("sea ship",output.toString());
    tap(b,"⇧");tap(b,"k");tap(b,"æ");tap(b,"t");tap(b,"Cat");assertEquals("sea shipCat",output.toString());
    tap(b,"k");service.onFinishInput();assertNull(find(b,"/k/"));
    info.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;service.onStartInput(info,false);assertNull(find(b,"æ"));assertNotNull(find(b,"密码栏 · 切换系统键盘"));
    info.inputType=InputType.TYPE_CLASS_NUMBER;service.onStartInput(info,false);tap(b,"7");assertEquals("sea shipCat7",output.toString());
    info.inputType=InputType.TYPE_CLASS_TEXT;service.onStartInput(info,false);tap(b,"ABC");tap(b,"a");tap(b,"123");tap(b,"4");tap(b,"ə");assertEquals("sea shipCat7a4",output.toString());
    service.onDestroy();
  }
}
