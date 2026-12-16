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
            AndroidBoardTest.waitReady(v);
            AndroidBoardTest.tap(v,"ʃ");AndroidBoardTest.tap(v,"ɪ");AndroidBoardTest.tap(v,"p");AndroidBoardTest.tap(v,"ship");
            AndroidBoardTest.tap(v,"ʃ");AndroidBoardTest.tap(v,"iː");AndroidBoardTest.tap(v,"p");
            render(v,"practice",720,1560);
            TextView sheep=(TextView)AndroidBoardTest.find(v,"sheep");
            org.junit.Assert.assertEquals("sheep",sheep.getText().toString());
            org.junit.Assert.assertTrue(sheep.isSelected());
            org.junit.Assert.assertEquals(1,sheep.getLayout().getLineCount());
            for(int line=0;line<1;line++)
                org.junit.Assert.assertTrue(sheep.getLayout().getLineRight(line)<=sheep.getWidth()-sheep.getPaddingLeft()-sheep.getPaddingRight()+1);
        }
    }
    static void render(View v,String name,int w,int h)throws Exception{
        v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(h,View.MeasureSpec.EXACTLY));
        v.layout(0,0,w,h);
        v.getViewTreeObserver().dispatchOnPreDraw();
        Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        v.draw(new Canvas(bmp));
        try(FileOutputStream stream=new FileOutputStream("build/"+name+".png")){
            bmp.compress(Bitmap.CompressFormat.PNG,100,stream);
        }
    }
}
