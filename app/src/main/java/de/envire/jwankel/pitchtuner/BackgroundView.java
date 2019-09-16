package de.envire.jwankel.pitchtuner;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;

/**
 * Created by 10142017 on 25/06/2016.
 */
public class BackgroundView extends View {
    Paint paint = new Paint();

    float x0;
    float y0;
    float r;
    float dMax;

    public BackgroundView(Context context, AttributeSet attrs) {
        super(context, attrs);

        calcScreenConfig();

        paint.setColor(Color.WHITE);
        paint.setTextSize(20);
        paint.setAntiAlias(true);

    }

    public void calcScreenConfig() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        ((Activity) getContext()).getWindowManager()
                .getDefaultDisplay()
                .getMetrics(displaymetrics);
        int height = displaymetrics.heightPixels;
        int width = displaymetrics.widthPixels;

        r = 1;//(float)( width / 2*.95);
        r = (float)( height * 3/4*.9);
        dMax = 100;
        x0 = width / 2;
        y0 = height *3/4;

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {

            y0 = height *7/8;
        }

        r = (float)( height * 3/4*.8);

    }

    public void updateMaximum(float fMax) {
        this.dMax = fMax;
        invalidate();
    }

    @Override
    public void onDraw(Canvas canvas) {

        double x;
        double y;
        double xs;
        double ys;

        int iSegments = 6;
        int iSegmentsDetail = iSegments*2;

        double ratio;
        String sTmp;

        double dRadStart = 0;
        double dRadCircle;

        dRadCircle = 2*Math.asin(x0*.9/r/180*Math.PI)*180/Math.PI;
        dRadStart = Math.PI/2 - dRadCircle/2;
/*
        for ( int i = 0; i <= iSegments; i++) {

            ratio = (double)i/(double)iSegments;

            x = r * 0.8 * Math.cos(ratio * dRadCircle + dRadStart) + x0;
            y = -r * 0.8 * Math.sin(ratio * dRadCircle + dRadStart) + y0;

            sTmp = String.valueOf((int)(ratio * dMax));
            Rect bounds = new Rect();
            paint.getTextBounds(sTmp, 0, 1, bounds);

            canvas.drawText(sTmp, (int) (x - paint.measureText(sTmp) / 2), (int) (y + bounds.height() / 2), paint);

        }
*/
        for ( int i = 0; i <= iSegmentsDetail; i++) {
            ratio = (double)i/(double)iSegmentsDetail;

            x = r * Math.cos(ratio * dRadCircle + dRadStart) + x0;
            y = -r * Math.sin(ratio * dRadCircle + dRadStart) + y0;

            xs = r* 0.95 * Math.cos(ratio * dRadCircle + dRadStart) + x0;
            ys = -r* 0.95 * Math.sin(ratio * dRadCircle + dRadStart) + y0;

            canvas.drawLine((int)x,(int)y,(int)xs,(int)ys, paint);
        }


    }

    public void changeVal(float r) {
        this.dMax = r;
    }
}