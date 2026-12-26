package com.nova.notch;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.FrameLayout;

public class NeonNotchView extends FrameLayout {
    Paint p=new Paint(3); float phase=0; Runnable ticker;
    public NeonNotchView(Context c){ super(c); setWillNotDraw(false); setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float w=getWidth(),h=getHeight(); if(w<=0||h<=0)return;
        float r=h/2f;
        p.setColor(Color.rgb(8,10,18)); p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(0,0,w,h,r,r,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3.2f);
        p.setShader(new SweepGradient(w/2,h/2,new int[]{Color.CYAN,Color.BLUE,Color.MAGENTA,Color.RED,Color.YELLOW,Color.GREEN,Color.CYAN},new float[]{0,.16f,.32f,.48f,.64f,.82f,1}));
        c.save(); c.rotate(phase,w/2,h/2); c.drawRoundRect(1.8f,1.8f,w-1.8f,h-1.8f,r,r,p); c.restore();
        p.setShader(null); p.setStyle(Paint.Style.FILL);
        phase=(phase+2.2f)%360;
        postInvalidateDelayed(32);
    }
}
