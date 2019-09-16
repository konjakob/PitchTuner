package de.envire.jwankel.pitchtuner;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;

/**
 * Created by 10142017 on 25/06/2016.
 */
public class DrawView extends View {
    Paint paint = new Paint();

    float x;
    float y;
    float x0;
    float y0;
    float r = 1;

    public void calcScreenConfig() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        ((Activity) getContext()).getWindowManager()
                .getDefaultDisplay()
                .getMetrics(displaymetrics);
        int height = displaymetrics.heightPixels;
        int width = displaymetrics.widthPixels;


        x0 = width/2;
        y0 = height*3/4;

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {

        } else {
            y0 = height *7/8;
        }

        r = (float)( height * 3/4*.8);

        setPivotX(x0);
        setPivotY(y0);

    }

    public DrawView(Context context, AttributeSet attrs) {
        super(context,attrs);

        x = 0;
        y = 0;

        calcScreenConfig();

        calcPos(0);

        paint.setAntiAlias(true);
        paint.setStrokeWidth(3f);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    // k is given in deg
    private void calcPos(double k) {


        float dRadStart = 0;
        float dRadCircle;

        dRadCircle = (float)(2*Math.asin(x0*.9/r/180*Math.PI)*180/Math.PI);
        dRadStart = (float)(Math.PI/2 - dRadCircle/2);
/*
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT) {
            dRadStart = (float)Math.PI/4;
        } else {

        }
*/
        //dRadCircle = (float)Math.PI + 2*dRadStart;

        //x = -r*(float)Math.cos(k* dRadCircle - dRadStart) + x0;
        //y = -r*(float)Math.sin(k* dRadCircle - dRadStart) + y0;
        if ( !Double.isNaN(k) ) {


            //xs = r* 0.95 * Math.cos(ratio * dRadCircle + dRadStart) + x0;
            //ys = -r* 0.95 * Math.sin(ratio * dRadCircle + dRadStart) + y0;


            x = -r * (float) Math.cos((k+1)/2 * dRadCircle + dRadStart) + x0;
            y = -r * (float) Math.sin((k+1)/2 * dRadCircle + dRadStart) + y0;
        }
    }

    @Override
    public void onDraw(Canvas canvas) {

        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(3.5f);
        canvas.drawLine((int)x0, (int)y0, (int)x, (int)y, paint);
        paint.setColor(Color.RED);
        paint.setStrokeWidth(3f);
        canvas.drawLine((int)x0, (int)y0, (int)x, (int)y, paint);
    }

    public void changeVal(double k) {
        calcPos(k);
        invalidate();
    }

}
