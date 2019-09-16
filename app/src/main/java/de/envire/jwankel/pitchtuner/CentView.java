package de.envire.jwankel.pitchtuner;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.View;

/**
 * Created by 10142017 on 04/10/2016.
 */
public class CentView  extends View {

    private Path mArc1;
    private Path mArc2;
    private Path mArc3;
    private Path mArc4;
    private Path mArc5;

    private Paint mPaintText;

    private String s1 = "";
    private String s2 = "";
    private String s3 = "";
    private String s4 = "";
    private String s5 = "";

    float x0;
    float y0;
    float r;
    float dMax;

    public CentView(Context context, AttributeSet attrs) {
        super(context, attrs);

        calcScreenConfig();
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


        double dRadStart = 0;
        double dRadCircle;

        dRadCircle = 2*Math.asin(x0*.9/r/180*Math.PI)*180/Math.PI;
        dRadStart = Math.PI/2 - dRadCircle/2;

        mArc1 = new Path();
        mArc2 = new Path();
        mArc3 = new Path();
        mArc4 = new Path();
        mArc5 = new Path();

        RectF oval = new RectF(x0-r,y0-r,x0+r,y0+r);

        mArc1.addArc(oval, (float)(270-(dRadCircle/2)*180/Math.PI), 200);
        mArc2.addArc(oval, (float)(250-(dRadCircle/4)*180/Math.PI), 40);
        mArc3.addArc(oval, 250, 40);
        mArc4.addArc(oval, (float)(250+(dRadCircle/4)*180/Math.PI), 40);
        mArc5.addArc(oval, (float)(230+(dRadCircle/2)*180/Math.PI), 40);

        mPaintText = new Paint(Paint.ANTI_ALIAS_FLAG);
        mPaintText.setStyle(Paint.Style.FILL_AND_STROKE);
        mPaintText.setColor(Color.WHITE);
        mPaintText.setTextSize(16f);

    }

    public void setText(String s1, String s2, String s3, String s4, String s5) {
        this.s1 = s1;
        this.s2 = s2;
        this.s3 = s3;
        this.s4 = s4;
        this.s5 = s5;
    }

    @Override
    public void onDraw(Canvas canvas) {

        mPaintText.setTextAlign(Paint.Align.LEFT);
        canvas.drawTextOnPath(s1, mArc1, 0, -10, mPaintText);

        mPaintText.setTextAlign(Paint.Align.CENTER);
        canvas.drawTextOnPath(s2, mArc2, 0, -10, mPaintText);

        mPaintText.setTextAlign(Paint.Align.CENTER);
        canvas.drawTextOnPath(s3, mArc3, 0, -10, mPaintText);

        mPaintText.setTextAlign(Paint.Align.CENTER);
        canvas.drawTextOnPath(s4, mArc4, 0, -10, mPaintText);

        mPaintText.setTextAlign(Paint.Align.RIGHT);
        canvas.drawTextOnPath(s5, mArc5, 0, -10, mPaintText);

        invalidate();

    }

}
