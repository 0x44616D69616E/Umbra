package org.veil.router;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.*;
final class GlassUi {
 static final int BG=0xff080f15, INK=0xfff2fbff, MUTED=0xffb3c6ce, ACC=0xff75e8de;
 static int dp(Context c,int v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable surface(Context c,boolean selected){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,selected?new int[]{0xff1b454a,0xff12282e}:new int[]{0xff1b2b35,0xff101b24});d.setCornerRadius(dp(c,18));d.setStroke(dp(c,1),selected?0xff75e8de:0xff3c5661);return d;}
 static void button(Context c,Button b,boolean selected){b.setAllCaps(false);b.setTextColor(INK);b.setTextSize(15);b.setMinHeight(dp(c,52));b.setMinimumHeight(dp(c,52));b.setPadding(dp(c,12),dp(c,10),dp(c,12),dp(c,10));b.setBackground(new RippleDrawable(ColorStateList.valueOf(0x3375e8de),surface(c,selected),null));}
 static void field(Context c,View v){v.setMinimumHeight(dp(c,52));v.setPadding(dp(c,12),dp(c,8),dp(c,12),dp(c,8));v.setBackground(surface(c,false));if(v instanceof Switch){Switch s=(Switch)v;s.setTextColor(INK);s.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{ACC,0xffbacad0}));s.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{0xff327e7d,0xff53646e}));}}
 static TextView heading(Context c,String s,int size){TextView t=new TextView(c);t.setText(s);t.setTextColor(INK);t.setTextSize(size);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
}
