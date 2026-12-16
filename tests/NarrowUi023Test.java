package org.bailong.phonime;
import static org.junit.Assert.*;
import android.app.*;
import android.view.*;
import android.widget.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import static org.bailong.phonime.AndroidBoardTest.*;

@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=35,qualifiers="w320dp-h740dp-xhdpi")
public class NarrowUi023Test {
    void checkText(TextView t){
        assertNotNull(t);
        assertTrue("unmeasured "+t.getText(),t.getWidth()>0&&t.getHeight()>0);
        for(int l=0;l<t.getLayout().getLineCount();l++){
            assertEquals("unwanted ellipsis "+t.getText(),0,t.getLayout().getEllipsisCount(l));
            assertTrue("horizontal clip "+t.getText(),t.getLayout().getLineRight(l)-t.getScrollX()<=t.getWidth()-t.getPaddingLeft()-t.getPaddingRight()+1);
        }
    }
    @Test public void narrowScreenAndVisibleStates()throws Exception{
      try(var activity=Robolectric.buildActivity(MainActivity.class).setup()){
        View v=activity.get().findViewById(android.R.id.content);
        waitReady(v);tap(v,"θ");tap(v,"r");
        KeyboardRender.render(v,"narrow-completion",640,1480);
        TextView result=(TextView)v.findViewWithTag("practice-result");
        assertTrue(result.getPaint().measureText(result.getHint().toString())<result.getWidth());
        TextView partial=(TextView)desc(v,"补全 through");assertNotNull(partial);
        assertEquals("through",partial.getText().toString());
        checkText(partial);
        assertNull("idle controls must leave the way while selecting",find(v,"模糊：开"));
        assertTrue(find(v,"⌫").performLongClick());KeyboardRender.render(v,"narrow-idle",640,1480);
        TextView toggle=(TextView)find(v,"模糊：开");checkText(toggle);
        TextView context=(TextView)find(v,"语境：开");checkText(context);
        assertTrue(toggle.getWidth()>=68*2&&toggle.getHeight()>=38*2);
        assertTrue(toggle.performClick());assertNull(find(v,"模糊：开"));assertNotNull(find(v,"模糊：关"));
        assertTrue(context.performClick());assertNull(find(v,"语境：开"));assertNotNull(find(v,"语境：关"));
        tap(v,"模糊：关");tap(v,"语境：关");
        tap(v,"贴纸：开");assertNotNull(find(v,"贴纸：关"));tap(v,"贴纸：关");
tap(v,"ʃ");tap(v,"iː");tap(v,"p");
        KeyboardRender.render(v,"narrow-exact",640,1480);
        TextView sheep=(TextView)find(v,"sheep"),ship=(TextView)find(v,"ship");
        checkText(sheep);checkText(ship);
        assertEquals("sheep",sheep.getText().toString());
        assertEquals("ship",ship.getText().toString());
        assertTrue(sheep.isSelected());
        assertEquals("近音 ship",ship.getContentDescription());
        assertTrue(((LinearLayout)sheep.getParent()).indexOfChild(sheep)<((LinearLayout)ship.getParent()).indexOfChild(ship));
        assertNull(find(v,"IPA"));assertNull(find(v,"清空"));assertNull(find(v,"词界"));
        assertNull(find(v,"空格"));assertNull(find(v,"选词"));assertNull(find(v,"近音"));
        assertNotNull(find(v,"␣"));assertNotNull(find(v,"↵"));
        for(String[] row:Keys.SYMBOLS)for(String label:row){
            TextView cell=(TextView)desc(v,"音标 "+label);checkText(cell);
            assertTrue("tiny key "+label,cell.getWidth()>=34*2&&cell.getHeight()>=38*2);
        }
        long now=android.os.SystemClock.uptimeMillis();
        MotionEvent d=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,sheep.getWidth()/2f,sheep.getHeight()/2f,0);
        MotionEvent u=MotionEvent.obtain(now,now+80,MotionEvent.ACTION_UP,sheep.getWidth()/2f,sheep.getHeight()/2f,0);
        assertTrue(sheep.dispatchTouchEvent(d));assertTrue(sheep.dispatchTouchEvent(u));d.recycle();u.recycle();
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertNull(desc(v,"候选 sheep"));assertNotNull(find(v,"sheep"));
      }
    }
    @Test public void longSpaceTouchOnlyAddsBoundary()throws Exception{
      try(var activity=Robolectric.buildActivity(MainActivity.class).setup()){
        View v=activity.get().findViewById(android.R.id.content);
        waitReady(v);
        tap(v,"aɪ");
        nativeHoldSpace(v);
        assertNotNull(find(v,"/aɪ | /"));
        TextView result=v.findViewWithTag("practice-result");
        assertEquals("",result.getText().toString());
        tap(v,"k");tap(v,"æ");tap(v,"n");
        nativeHoldSpace(v);
        assertEquals("",result.getText().toString());
        tap(v,"s");tap(v,"iː");
        tap(v,"I can see");assertEquals("I can see",result.getText().toString());
      }
    }
    private void nativeHoldSpace(View root)throws Exception{
        KeyboardRender.render(root,"hold-space",640,1480);
        View key=find(root,"␣");assertNotNull(key);assertTrue(key.isAttachedToWindow());
        long now=android.os.SystemClock.uptimeMillis();
        MotionEvent d=MotionEvent.obtain(now,now,MotionEvent.ACTION_DOWN,key.getWidth()/2f,key.getHeight()/2f,0);
        assertTrue(key.dispatchTouchEvent(d));d.recycle();
        org.robolectric.shadows.ShadowLooper.idleMainLooper(ViewConfiguration.getLongPressTimeout()+100,java.util.concurrent.TimeUnit.MILLISECONDS);
        MotionEvent u=MotionEvent.obtain(now,android.os.SystemClock.uptimeMillis(),MotionEvent.ACTION_UP,key.getWidth()/2f,key.getHeight()/2f,0);
        assertTrue(key.dispatchTouchEvent(u));u.recycle();
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
    }
    @Test @Config(qualifiers="w740dp-h360dp-land-xhdpi") public void compactKeyboardFits(){
       PhoneticIME s=Robolectric.buildService(PhoneticIME.class).create().get();
       try{
         Board b=(Board)s.onCreateInputView();
         b.measure(View.MeasureSpec.makeMeasureSpec(1480,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.AT_MOST));
         b.layout(0,0,b.getMeasuredWidth(),b.getMeasuredHeight());
         assertTrue("landscape keyboard too tall",b.getHeight()<640);
         checkText((TextView)find(b,"模糊：开"));
       }finally{s.onDestroy();}
    }
}
