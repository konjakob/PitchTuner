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
 * Created by 10142017 on 30/06/2016.
 */
public class TargetCircle extends View {

    Paint p1 = new Paint();

    float x0;
    float y0;
    float r;

    int iRings = 0;

    public void calcScreenConfig() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        ((Activity) getContext()).getWindowManager()
                .getDefaultDisplay()
                .getMetrics(displaymetrics);
        int height = displaymetrics.heightPixels;
        int width = displaymetrics.widthPixels;


        r = (float)(width / 10);
        x0 = width / 2;
        y0 = height/3;

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            r = height/10;
            y0 = height /2;
        }

    }

    public TargetCircle(Context context, AttributeSet attrs) {
        super(context, attrs);

        calcScreenConfig();

        p1.setColor(Color.WHITE);
        p1.setStrokeWidth(1);
        p1.setStyle(Paint.Style.STROKE);
        p1.setAntiAlias(true);
    }
    @Override
    public void onDraw(Canvas canvas) {

        for ( int i = 0; i < iRings; i++) {
            canvas.drawCircle(x0, y0, r -i*10, p1);
        }

        if ( iRings == 5 ) {
            p1.setColor(Color.GREEN);
            p1.setStyle(Paint.Style.FILL_AND_STROKE);
            canvas.drawCircle(x0,y0,r-4*10,p1);
            p1.setColor(Color.WHITE);
            p1.setStyle(Paint.Style.STROKE);
        }
    }

    public void drawRings(int k) {
        iRings = k;
        invalidate();
    }

}
