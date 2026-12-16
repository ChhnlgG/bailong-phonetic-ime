package org.bailong.phonime;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.text.TextUtils;
import android.widget.TextView;
import android.util.TypedValue;

final class Skin {
    static final int BG=0xfff6f5fc,PANEL=0xfffaf9fe,KEY=0xffefedf7,INK=0xff2f2c45,
        DIM=0xff66617b,VIOLET=0xff634e97,VKEY=0xffebe4fa,MINT=0xff61528f,LOW=0xfff0ecf7,LABEL=0xff766590,
        WARN=0xff805437,LINE=0xffe2dcef,GREEN_TILE=0xffebe6fc,MINT_INK=0xff4b366f,WARN_TILE=0xfff4edf1,CTRL=0xfff4f0fa;
    static int dp(Context c,float value){return Math.round(c.getResources().getDisplayMetrics().density*value);}
    static GradientDrawable shape(Context c,int color,int radius){return shape(c,color,radius,0);}
    static GradientDrawable shape(Context c,int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));
        if(stroke!=0)d.setStroke(dp(c,1),stroke);
        return d;
    }
    static GradientDrawable hero(Context c){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffeffff,0xfff6f2ff,0xffece7fb});
        d.setCornerRadius(dp(c,24));d.setStroke(dp(c,1),0xffe5dcf6);return d;
    }
    static Drawable ripple(Context c,int bg,int stroke,int r){
        // A rounded mask ensures even visually unboxed glyphs give clear touch feedback.
        return new RippleDrawable(ColorStateList.valueOf(0x277c5ab9),
                bg==0&&stroke==0?null:shape(c,bg,r,stroke),shape(c,0xffffffff,r));
    }
    static TextView text(Context c,String value,int fg,int size,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextColor(fg);t.setTextSize(TypedValue.COMPLEX_UNIT_SP,size);
        t.setIncludeFontPadding(false);t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;
    }
    static TextView button(Context c,String value,int fg,int bg,int size,Runnable action){
        TextView t=text(c,value,fg,size,false);t.setSingleLine(true);t.setHorizontallyScrolling(false);t.setEllipsize(TextUtils.TruncateAt.END);t.setClickable(true);
        t.setFocusable(true);t.setPadding(0,0,0,0);t.setGravity(Gravity.CENTER);
        t.setBackground(ripple(c,bg,0,9));t.setOnClickListener(v->action.run());return t;
    }
    static int stickerId(Context c){return c.getResources().getIdentifier("bailong_sticker","drawable",c.getPackageName());}
}
