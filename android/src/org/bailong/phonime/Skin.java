package org.bailong.phonime;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.TextView;
import android.util.TypedValue;
final class Skin {
    static final int BG=0xff10101c,PANEL=0xff1b1a2b,KEY=0xff302e45,INK=0xfff4efff,
        DIM=0xffc1bcd2,VIOLET=0xffcebaff,VKEY=0xff423459,MINT=0xff97eed7,LOW=0xff28263b, WARN=0xffffbdab;
    static int dp(Context c,float value){return Math.round(c.getResources().getDisplayMetrics().density*value);}
    static GradientDrawable shape(Context c,int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));return d;
    }
    static TextView text(Context c,String value,int fg,int size,boolean bold){
        TextView t=new TextView(c);t.setText(value);t.setTextColor(fg);t.setTextSize(TypedValue.COMPLEX_UNIT_SP,size);
        t.setIncludeFontPadding(false);t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));return t;
    }
    static TextView button(Context c,String value,int fg,int bg,int size,Runnable action){
        TextView t=text(c,value,fg,size,false);t.setSingleLine(true);t.setClickable(true);
        t.setFocusable(false);t.setPadding(0,0,0,0);t.setGravity(Gravity.CENTER);
        t.setBackground(new RippleDrawable(ColorStateList.valueOf(0x50ffffff),shape(c,bg,10),null));
        t.setOnClickListener(v->action.run());return t;
    }
}
