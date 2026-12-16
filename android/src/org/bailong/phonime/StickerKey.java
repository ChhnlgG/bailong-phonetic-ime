package org.bailong.phonime;

import android.content.Context;
import android.graphics.*;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;
import static org.bailong.phonime.Skin.*;

/** A real key with separately drawn art and affordance, not an image replacing a control. */
final class StickerKey extends TextView {
    private final boolean space;
    private final Bitmap face;
    private final Rect crop;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Path path=new Path();
    private final RectF dst=new RectF();
    private boolean decorated=true;
    private String mark;
    StickerKey(Context c,Bitmap portrait,boolean space,Runnable action){
        super(c);this.space=space;face=portrait;
        int w=face==null?168:face.getWidth(),h=face==null?168:face.getHeight();
        crop=space?new Rect(w*10/168,h*55/168,w*158/168,h*164/168):
                   new Rect(w*32/168,h*7/168,w*137/168,h*112/168);
        setGravity(Gravity.CENTER);setSingleLine(true);setFocusable(true);setClickable(true);
        setTextSize(TypedValue.COMPLEX_UNIT_DIP,18);
        setBackground(ripple(c,space?0xfff7f4fc:GREEN_TILE,0,11));
        setOnClickListener(v->action.run());
        state(space?"␣":"↵",true,true);
    }
    void state(String next,boolean show,boolean allowed){
        if(!next.equals(mark)){mark=next;setText(mark);}
        decorated=show;setAlpha(allowed?1f:.50f);invalidate();
    }
    @Override protected void onDraw(Canvas c){
        final float w=getWidth(),h=getHeight(),u=getResources().getDisplayMetrics().density;
        float x=w*.5f,y=h*.5f;
        final boolean art=decorated&&face!=null&&w>=28*u&&h>=21*u;
        if(art){
            paint.setColor(0xffffffff);paint.setAlpha(255);paint.setStyle(Paint.Style.FILL);
            if(space){
                float ht=Math.min(h*.87f,35*u),wd=Math.min(w*.58f,ht*1.32f);
                dst.set(w*.08f,h-ht-1*u,w*.08f+wd,h-1*u);
                x=w*.76f;
            }else{
                float dk=Math.min(h*.82f,w*.70f);
                dst.set(w*.015f,h*.03f,w*.015f+dk,h*.03f+dk);
                x=w*.74f;y=h*.71f;
            }
            c.drawBitmap(face,crop,dst,paint);
            if(!space){
                paint.setColor(0xfff9f5ff);
                c.drawCircle(x,y,9*u,paint);
            }
        }
        paint.setColor(0xff59457f);paint.setStrokeCap(Paint.Cap.ROUND);paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(u*(space?1.65f:1.5f));paint.setStyle(Paint.Style.STROKE);
        path.reset();
        float s=Math.min(1f,h/(37*u))*u;
        if(space){
            path.moveTo(x-7*s,y-2*s);path.lineTo(x-7*s,y+4*s);path.lineTo(x+7*s,y+4*s);path.lineTo(x+7*s,y-2*s);
        }else if(mark.equals("✓")){
            path.moveTo(x-5*s,y);path.lineTo(x-1.5f*s,y+3.5f*s);path.lineTo(x+5.5f*s,y-4.5f*s);
        }else if(mark.equals("⌕")){
            c.drawCircle(x-1.5f*s,y-1.5f*s,3.7f*s,paint);
            path.moveTo(x+1*s,y+1*s);path.lineTo(x+5*s,y+5*s);
        }else if(mark.equals("→")||mark.equals("←")||mark.equals("➤")){
            int dir=mark.equals("←")?-1:1;
            path.moveTo(x-dir*5*s,y);path.lineTo(x+dir*5.5f*s,y);path.moveTo(x+dir*2*s,y-3.5f*s);
            path.lineTo(x+dir*5.5f*s,y);path.lineTo(x+dir*2*s,y+3.5f*s);
        }else{
            path.moveTo(x+5*s,y-5*s);path.lineTo(x+5*s,y+2*s);path.lineTo(x-5.5f*s,y+2*s);
            path.moveTo(x-2*s,y-1.5f*s);path.lineTo(x-5.5f*s,y+2*s);path.lineTo(x-2*s,y+5.5f*s);
        }
        c.drawPath(path,paint);
    }
}
