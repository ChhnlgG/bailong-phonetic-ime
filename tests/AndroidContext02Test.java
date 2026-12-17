package org.bailong.phonime;
import static org.junit.Assert.*;
import android.text.InputType;
import android.view.View;
import android.view.inputmethod.*;
import android.widget.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk={29,35},qualifiers="w360dp-h780dp-xhdpi")
public class AndroidContext02Test {
  static void tap(View root,String label){AndroidBoardTest.tap(root,label);}
  static View desc(View root,String s){return AndroidBoardTest.desc(root,s);}
  static void waitFor(AtomicInteger n,int expected)throws Exception{
    for(int i=0;i<200&&(n.get()<expected||i<4);i++){Thread.sleep(10);ShadowLooper.idleMainLooper();}
    assertEquals(expected,n.get());
  }
  static int position(View root,String s){
    View button=desc(root,s);assertNotNull(s,button);
    return ((LinearLayout)button.getParent()).indexOfChild(button);
  }
  @Test public void permittedContextAndLeakPrevention()throws Exception{
    var ctrl=Robolectric.buildService(PhoneticIME.class).create();
    PhoneticIME service=ctrl.get();
    Board board=(Board)service.onCreateInputView();
    StringBuilder editor=new StringBuilder();
    AtomicInteger requests=new AtomicInteger();
    final String[] left={"we sailed across the "};
    InputConnection ic=new BaseInputConnection(board,true){
      @Override public CharSequence getTextBeforeCursor(int count,int flags){
        assertEquals(64,count);assertEquals(0,flags);
        requests.incrementAndGet();return left[0];
      }
      @Override public boolean commitText(CharSequence t,int caret){editor.append(t);return true;}
    };
    ReflectionHelpers.setField(service,"mStartedInputConnection",ic);
    EditorInfo normal=new EditorInfo();normal.inputType=InputType.TYPE_CLASS_TEXT;
    service.onStartInput(normal,false);AndroidBoardTest.waitReady(board);
    tap(board,"s");tap(board,"iː");waitFor(requests,1);
    assertTrue(position(board,"候选 sea")<position(board,"候选 see"));
    tap(board,"sea");assertEquals("sea",editor.toString());
    left[0]="I can ";
    tap(board,"s");tap(board,"iː");waitFor(requests,2);
    assertTrue(position(board,"候选 see")<position(board,"候选 sea"));
    tap(board,"see");assertEquals("seasee",editor.toString());
    left[0]="please ";
    tap(board,"r");tap(board,"aɪ");tap(board,"t");waitFor(requests,3);
    assertTrue(position(board,"候选 write")<position(board,"候选 right"));
    tap(board,"write");assertEquals("seaseewrite",editor.toString());
    left[0]="across the ";
    tap(board,"s");tap(board,"iː");waitFor(requests,4);
    service.onUpdateSelection(20,20,1,1,-1,-1);
    assertNull(desc(board,"候选 sea"));
    assertNull(AndroidBoardTest.find(board,"/siː/"));
    assertEquals("seaseewrite",editor.toString());
    EditorInfo hidden=new EditorInfo();hidden.inputType=InputType.TYPE_CLASS_TEXT;
    hidden.imeOptions=EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
    left[0]="across the ";
    service.onStartInput(hidden,false);tap(board,"s");tap(board,"iː");waitFor(requests,4);
    assertTrue(position(board,"候选 see")<position(board,"候选 sea"));
    assertNotNull(desc(board,"本字段不能读取语境"));
    EditorInfo email=new EditorInfo();email.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;
    service.onStartInput(email,false);tap(board,"s");tap(board,"iː");waitFor(requests,4);
    assertNotNull(desc(board,"本字段不能读取语境"));
    EditorInfo url=new EditorInfo();url.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI;
    service.onStartInput(url,false);tap(board,"s");tap(board,"iː");waitFor(requests,4);
    EditorInfo privateOption=new EditorInfo();privateOption.inputType=InputType.TYPE_CLASS_TEXT;privateOption.privateImeOptions="incognitoMode";
    service.onStartInput(privateOption,false);tap(board,"s");tap(board,"iː");waitFor(requests,4);
    EditorInfo secure=new EditorInfo();secure.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    service.onStartInput(secure,false);
    assertNull(AndroidBoardTest.find(board,"s"));assertNotNull(AndroidBoardTest.find(board,"密码栏 · 切换系统键盘"));
    waitFor(requests,4);
    service.onFinishInput();ctrl.destroy();
  }
  static void checkPrefix(Board b,AtomicInteger requests,int expectedReads,boolean preferWrite)throws Exception{
    tap(b,"r");tap(b,"aɪ");waitFor(requests,expectedReads);
    assertEquals(0,position(b,"候选 rye"));
    int right=position(b,"补全 right"),write=position(b,"补全 write");
    assertTrue("right="+right+", write="+write+", preferWrite="+preferWrite,
        preferWrite?write<right:right<write);
  }
  @Test public void completionContextRespectsToggleAndEditor()throws Exception{
    var ctrl=Robolectric.buildService(PhoneticIME.class).create();
    PhoneticIME service=ctrl.get();
    try{
      Board b=(Board)service.onCreateInputView();
      AtomicInteger requests=new AtomicInteger();
      InputConnection ic=new BaseInputConnection(b,true){
        @Override public CharSequence getTextBeforeCursor(int count,int flags){
          requests.incrementAndGet();return "please ";
        }
      };
      ReflectionHelpers.setField(service,"mStartedInputConnection",ic);
      EditorInfo normal=new EditorInfo();normal.inputType=InputType.TYPE_CLASS_TEXT;
      service.onStartInput(normal,false);AndroidBoardTest.waitReady(b);
      tap(b,"语境：开");
      checkPrefix(b,requests,0,false);
      assertTrue(AndroidBoardTest.find(b,"⌫").performLongClick());
      tap(b,"语境：关");
      checkPrefix(b,requests,1,true);

      // Change fields mid-composition: ignore the last "please" and don't read again.
      EditorInfo email=new EditorInfo();
      email.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS;
      service.onStartInput(email,false);
      assertNotNull(desc(b,"本字段不能读取语境"));
      checkPrefix(b,requests,1,false);
      EditorInfo password=new EditorInfo();
      password.inputType=InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD;
      service.onStartInput(password,false);
      assertNull(desc(b,"补全 write"));assertNull(desc(b,"音标 r"));
      assertNotNull(AndroidBoardTest.find(b,"密码栏 · 切换系统键盘"));
      waitFor(requests,1);
    }finally{service.onFinishInput();ctrl.destroy();}
  }
  @Test public void displayFuzzyAndBuildWholePhrase()throws Exception{
    try(var ctrl=Robolectric.buildActivity(MainActivity.class).setup()){
      View root=ctrl.get().getWindow().getDecorView();
      AndroidBoardTest.waitReady(root);
      tap(root,"k");tap(root,"e");tap(root,"t");
      assertNotNull(desc(root,"近音 cat"));
      if(desc(root,"候选 kett")!=null)assertTrue(position(root,"近音 cat")>position(root,"候选 kett"));
      // Visible switches are in the idle toolbar. Clear, change one setting, then retry.
      assertTrue(AndroidBoardTest.find(root,"⌫").performLongClick());tap(root,"模糊：开");
      tap(root,"k");tap(root,"e");tap(root,"t");assertNull(desc(root,"近音 cat"));
      assertTrue(AndroidBoardTest.find(root,"⌫").performLongClick());tap(root,"模糊：关");
      tap(root,"重新试打");
      tap(root,"aɪ");assertTrue(AndroidBoardTest.find(root,"␣").performLongClick());tap(root,"k");tap(root,"æ");tap(root,"n");assertTrue(AndroidBoardTest.find(root,"␣").performLongClick());
      tap(root,"s");tap(root,"iː");
      assertNotNull(desc(root,"候选 I can see"));
      tap(root,"I can see");assertNotNull(AndroidBoardTest.find(root,"I can see"));
    }
  }
}
