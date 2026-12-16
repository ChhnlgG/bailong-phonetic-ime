package org.bailong.phonime;
import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.widget.TextView;
import android.os.Looper;
import android.view.ViewGroup;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,qualifiers="w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class KeyboardRender {
    @Test public void render()throws Exception{
        try(org.robolectric.android.controller.ActivityController<MainActivity> ctrl=Robolectric.buildActivity(MainActivity.class).setup()){
            MainActivity a=ctrl.get();View v=a.findViewById(android.R.id.content);
            AndroidBoardTest.waitReady(v);AndroidBoardTest.tap(v,"s");AndroidBoardTest.tap(v,"iː");
            int w=720,h=1560;
            v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
            v.layout(0,0,w,h);
            v.getViewTreeObserver().dispatchOnPreDraw();
            TextView see=(TextView)AndroidBoardTest.find(v,"see");
            if (see.getLayout().getLineLeft(0)<0 || see.getLayout().getLineRight(0)>see.getWidth()-see.getPaddingLeft()-see.getPaddingRight())
                throw new AssertionError("Candidate label incorrectly aligned");
            System.out.println("see: "+see.getWidth()+"x"+see.getHeight()+" layout "+see.getLayout().getWidth()+" "+see.getLayout().getLineLeft(0)+" "+see.getScrollX());
            Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            v.draw(new Canvas(bmp));try(FileOutputStream stream=new FileOutputStream("build/practice.png")){
                bmp.compress(Bitmap.CompressFormat.PNG,100,stream);
            }
        }
    }
}
