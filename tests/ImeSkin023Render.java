package org.bailong.phonime;
import static org.bailong.phonime.AndroidBoardTest.*;
import static org.junit.Assert.*;
import android.view.View;
import android.view.inputmethod.*;
import android.text.InputType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=35,qualifiers="w320dp-h740dp-xhdpi")
public class ImeSkin023Render {
  private static void snap(Board b,String name)throws Exception{
    b.measure(View.MeasureSpec.makeMeasureSpec(640,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(1200,View.MeasureSpec.AT_MOST));
    int h=b.getMeasuredHeight();assertTrue("unexpected height "+h,h>=590&&h<=740);
    KeyboardRender.render(b,name,640,h);
  }
  @Test public void idleExactNearAndNoMatch()throws Exception{
    var ctrl=Robolectric.buildService(PhoneticIME.class).create();
    var app=ctrl.get();Board b=(Board)app.onCreateInputView();
    StringBuilder actual=new StringBuilder();
    java.util.concurrent.atomic.AtomicInteger action=new java.util.concurrent.atomic.AtomicInteger(-1);
    var ic=new BaseInputConnection(b,true){
       @Override public boolean commitText(CharSequence t,int pos){actual.append(t);return true;}
       @Override public boolean performEditorAction(int code){action.set(code);return true;}
       @Override public CharSequence getTextBeforeCursor(int n,int flags){return "I saw a ";}
    };
    ReflectionHelpers.setField(app,"mStartedInputConnection",ic);
    EditorInfo field=new EditorInfo();field.inputType=InputType.TYPE_CLASS_TEXT;app.onStartInput(field,false);waitReady(b);
    snap(b,"ime-idle-320");assertNotNull(find(b,"␣"));assertNotNull(find(b,"↵"));

    tap(b,"ʃ");tap(b,"iː");tap(b,"p");org.robolectric.shadows.ShadowLooper.idleMainLooper();
    assertNotNull(desc(b,"候选 sheep"));assertNotNull(desc(b,"近音 ship"));assertNotNull(find(b,"/ʃiːp/"));
    assertEquals(View.GONE,b.findViewById(android.R.id.custom).getVisibility());
    assertEquals("",actual.toString());assertNull(find(b,"IPA"));assertNull(find(b,"词界"));assertNull(find(b,"清空"));
    snap(b,"ime-candidates-320");tap(b,"↵");assertEquals("sheep",actual.toString());
    tap(b,"k");tap(b,"æ");tap(b,"t");tap(b,"␣");assertEquals("sheepcat ",actual.toString());

    tap(b,"k");tap(b,"t");tap(b,"æ");assertNotNull(desc(b,"近音 cat"));assertEquals(.50f,find(b,"␣").getAlpha(),.001f);
    snap(b,"ime-near-only-320");tap(b,"␣");tap(b,"↵");assertEquals("sheepcat ",actual.toString());
    tap(b,"cat");assertEquals("sheepcat cat",actual.toString());

    for(int i=0;i<8;i++)tap(b,"z");
    assertNotNull(desc(b,"没有匹配的候选"));assertEquals(.50f,find(b,"↵").getAlpha(),.001f);
    snap(b,"ime-no-match-320");tap(b,"↵");tap(b,"␣");assertEquals("sheepcat cat",actual.toString());
    assertTrue(find(b,"⌫").performLongClick());assertNotNull(find(b,"贴纸：开"));assertNull(find(b,"/zzzzzzzz/"));

    field.imeOptions=EditorInfo.IME_ACTION_SEARCH;ReflectionHelpers.setField(app,"mInputEditorInfo",field);app.onStartInput(field,false);
    assertNotNull(find(b,"⌕"));assertEquals("搜索",find(b,"⌕").getContentDescription());tap(b,"⌕");
    assertEquals(EditorInfo.IME_ACTION_SEARCH,action.get());assertEquals("sheepcat cat",actual.toString());
    app.onFinishInput();ctrl.destroy();
  }
}
