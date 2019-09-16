package de.envire.jwankel.pitchtuner;

import java.text.DecimalFormat;

/**
 * Created by 10142017 on 29/09/2016.
 */
public class SoundNote {

    public static double f0 = 440;
    public static double a = Math.pow((double)2,(double)(1./12.));
    DecimalFormat df = new DecimalFormat("###.#");
    double cents;
    double n;
    double currentRefNote;
    int n_norm;

    float pitchInHz;

    double getCents() {
        return cents;
    }

    int getN() {
        return (int)n;
    }

    int getNorm() {
        return n_norm;
    }

    float getPitchInHz() {
        return pitchInHz;
    }


    public SoundNote(float pInHz) {

        pitchInHz = pInHz;

        // n
        n = Math.round( Math.log(pitchInHz/f0)/Math.log(a));

        // current pitch we are aiming for
        currentRefNote = f0*Math.pow(a,n);

        // cents
        cents = 1200*Math.log10(pitchInHz/currentRefNote)/Math.log10(2);



        // the n of the note name (0 to 12)
        n_norm = (int)n+9;
        n_norm = (n_norm % 12) + (n_norm < 0 ? 12 : 0);

        if (n_norm == 12) {
            n_norm = 0;
        }

        //((TextView)findViewById(R.id.text4)).setText(noteNames[n_norm]);

        // normalize the cents
        //double radPos = cents/50*(relPointer*180/Math.PI);

        //cents = Math.abs(cents);
    }

}
