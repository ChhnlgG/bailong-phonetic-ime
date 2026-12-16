package org.bailong.phonime;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** One shared keyboard surface, with a local, low-contrast character silhouette. */
final class KeyboardVeil extends Drawable {
    private final android.content.Context context;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private int strip;
    KeyboardVeil(android.content.Context context,int strip) {
        this.context=context;this.strip=strip;
    }
    void strip(int v){if(v!=strip){strip=v;invalidateSelf();}}
    @Override public void draw(Canvas canvas){
        Rect box=getBounds();if(box.isEmpty())return;
        int w=box.width(),h=box.height();
        float g=Math.min(h*.24f,strip),amplitude=Skin.dp(context,3);
        p.setAlpha(255);
        p.setShader(new LinearGradient(0,0,w*.75f,h,0xfffdfdff,0xffeeeaf9,Shader.TileMode.CLAMP));
        canvas.drawRect(box,p);p.setShader(null);
        Path wave=new Path();wave.moveTo(0,0);wave.lineTo(w,0);wave.lineTo(w,g);
        // Gentle waves end exactly at the edges so there is no seam where Android anchors the pane.
        int k=Math.max(1,Math.round(w/(float)Skin.dp(context,91)));
        float d=w/(float)k;
        for(int i=k;i>0;--i){float x=i*d;wave.cubicTo(x-.18f*d,g+amplitude,x-.31f*d,g+amplitude,x-.50f*d,g);wave.cubicTo(x-.65f*d,g-amplitude,x-.82f*d,g-amplitude,x-d,g);}
        wave.close();
        p.setColor(0xfffefcff);canvas.drawPath(wave,p);
        p.setColor(0xffdcd4ef);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Skin.dp(context,1)*.6f);
        canvas.drawPath(wave,p);p.setStyle(Paint.Style.FILL);
    }
    @Override public void setAlpha(int value){}
    @Override public void setColorFilter(ColorFilter f){}
    @Override public int getOpacity(){return PixelFormat.OPAQUE;}
}
