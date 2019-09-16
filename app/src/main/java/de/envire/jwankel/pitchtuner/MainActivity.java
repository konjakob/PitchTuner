package de.envire.jwankel.pitchtuner;


import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.media.AudioRecord;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.preference.PreferenceManager;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.SparseArray;
import android.view.View;
import android.view.WindowManager;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;
import java.text.DecimalFormat;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.io.android.AudioDispatcherFactory;
import be.tarsos.dsp.pitch.PitchDetectionHandler;
import be.tarsos.dsp.pitch.PitchProcessor;

public class MainActivity extends AppCompatActivity {

    DecimalFormat df = new DecimalFormat("###.#");
    DecimalFormat df1 = new DecimalFormat("###");
    DrawView drawView;
    TargetCircle tc;
    CentView cv;
    TextView text;
    SharedPreferences.OnSharedPreferenceChangeListener listener;
    SharedPreferences prefs;
    public static final int PERMISSIONS_REQUEST_RECORD_AUDIO = 1;

    String[] noteNames;
    private boolean detecting = false;
    Space s1;
    Space s2;
    int lastN = -1;
    int screenWidth;
    int screenHeight;
    double relPointer;
    HorizontalScrollView hsv;

    static int freq = 22050;
    private AudioDispatcher dispatcher;
    private PitchDetectionHandler detectionHandler;
    private PitchProcessor pitchProcessor;
    private Handler handler;

    //private Thread tAudioListener;

    //HashMap hm = new HashMap<Integer, TextView>();
    SparseArray sa = new SparseArray<>();

    int iRing1 = 40;
    int iRing2 = 30;
    int iRing3 = 20;
    int iRing4 = 10;

    int iTime = 440;

    void resetNoteColors() {
        for ( int i = 0; i < sa.size(); i++) {
            TextView t = (TextView)sa.get(i);
            t.setTextColor(Color.GRAY);
            t.invalidate();
        }
    }

    private void uiCalc() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        getWindowManager()
                .getDefaultDisplay()
                .getMetrics(displaymetrics);
        screenHeight = displaymetrics.heightPixels;
        screenWidth = displaymetrics.widthPixels;

        relPointer = Math.asin(screenWidth/2*.9/( screenHeight * 3/4*.8)/180*Math.PI)*180/Math.PI;
        text.setY(screenHeight/2);

        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            text.setY(screenHeight*2/3);
        }

    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        switch (requestCode) {
            case PERMISSIONS_REQUEST_RECORD_AUDIO: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    startDetection();
                } else {
                    // permission denied, boo! Disable the
                    // functionality that depends on this permission.
                }
                return;
            }

            // other 'case' lines to check for other
            // permissions this app might request.
        }
    }

    public void startDetection() {
        //Log.d(this.getLocalClassName(), "Detecting");
        if (detecting) {
            return;
        }

        // check if we have the rights to record audio
        // Here, thisActivity is the current activity
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {

            // Permission is not granted
            // Should we show an explanation?
            if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                    Manifest.permission.RECORD_AUDIO)) {
                // Show an explanation to the user *asynchronously* -- don't block
                // this thread waiting for the user's response! After the user
                // sees the explanation, try again to request the permission.
                new PermissionDeclarationDialogFragment().show(getSupportFragmentManager(), "dialog");
                return;
            } else {
                // No explanation needed; request the permission
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        PERMISSIONS_REQUEST_RECORD_AUDIO);

                return;

                // MY_PERMISSIONS_REQUEST_READ_CONTACTS is an
                // app-defined int constant. The callback method gets the
                // result of the request.
            }
        } else {
            // Permission has already been granted
        }

        int var3 = AudioRecord.getMinBufferSize(22050, 16, 2);
        if ( var3 < 1 ) {
            var3 = 7680;
        }

        try {
            dispatcher = AudioDispatcherFactory.fromDefaultMicrophone(freq, var3, 0);
        } catch (IllegalArgumentException e) {
            // todo: try other values for var3
            var3 = connectMic(1024,1);
            if ( var3 < 1 ) {
                //Toast.makeText(this, "Could not connect to the microphone.", Toast.LENGTH_SHORT).show();
                return;
            }
        }


        //dispatcher = AudioDispatcherFactory.fromDefaultMicrophone(freq, var3, 0);
        pitchProcessor = new PitchProcessor(PitchProcessor.PitchEstimationAlgorithm.FFT_YIN,
                freq, var3, detectionHandler);

        new Thread(dispatcher, "Audio Dispatcher").start();
        dispatcher
                .addAudioProcessor(pitchProcessor);
        detecting = true;
    }

    private int connectMic(int iBufferSize, int i) {
        try {
            dispatcher = AudioDispatcherFactory.fromDefaultMicrophone(freq, iBufferSize, 0);
        } catch (IllegalArgumentException e) {
            if ( i < 6 ) {
                return connectMic(2*iBufferSize,i+1);
            } else {
                return 0;
            }
        }
        return iBufferSize;
    }

    public void stopDetection() {
        //Log.d(this.getLocalClassName(), "Stop Detecting");
        if (!detecting) {
            return;
        }
        dispatcher.removeAudioProcessor(pitchProcessor);
        dispatcher.stop();
        //textView.setText("Sound disabled");
        detecting = false;
    }

    private void generateNoteBar() {
        LinearLayout ll = (LinearLayout) findViewById(R.id.linNotes);

        sa.clear();
        try {
            ll.removeAllViews();
        } catch (NullPointerException e) {
            // TODO: do something usefull
        }
        s1 = new Space(this);
        //s1.setPadding(screenWidth/2,0,screenWidth/2,0);
        //s1.getLayoutParams().width = screenWidth/2;

        ll.addView(s1);
        for ( int i = 0; i < 12; i++) {
            TextView t = new TextView(this);
            t.setText("  " + noteNames[i] + "  ");
            t.setTextSize(30);
            t.setTextColor(Color.WHITE);
            ll.addView(t);
            sa.put(i,t);
        }
        s2 = new Space(this);

        ll.addView(s2);

        // add the space before and after the first and last note
        s2.getLayoutParams().width = screenWidth/2;
        s1.getLayoutParams().width = screenWidth/2;

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        drawView = (DrawView) findViewById(R.id.myDrawView1);
        tc = (TargetCircle) findViewById(R.id.viewTarget);
        text = (TextView) findViewById(R.id.textView1);
        hsv = (HorizontalScrollView) findViewById(R.id.scroll1);
        cv = (CentView)findViewById(R.id.myCentBackground);

        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(this);
        switch (SP.getString("prefNoteSystem", "0")) {
            case "0":
                noteNames = getResources().getStringArray(R.array.notes_de_sharp);
                break;
            case "1":
                noteNames = getResources().getStringArray(R.array.notes_de_flat);
                break;
            case "2":
                noteNames = getResources().getStringArray(R.array.notes_fr_sharp);
                break;
            case "3":
                noteNames = getResources().getStringArray(R.array.notes_fr_flat);
                break;
            default:
                noteNames = getResources().getStringArray(R.array.notes_de_sharp);
                break;
        }
        /*
        if ( SP.getString("prefNoteSystem", "0").equals("0") ) {
            noteNames = getResources().getStringArray(R.array.notes_de);
        } else {
            noteNames = getResources().getStringArray(R.array.notes_fr);
        }*/

        SoundNote.f0 = Double.parseDouble(SP.getString("prefRefNote", String.valueOf(SoundNote.f0)));

        iRing1 = SP.getInt("prefRing1", 40);
        iRing2 = SP.getInt("prefRing2", 30);
        iRing3 = SP.getInt("prefRing3", 20);
        iRing4 = SP.getInt("prefRing4", 10);

        uiCalc();

        try {
            hsv.setSmoothScrollingEnabled(true);
        } catch (NullPointerException e) {
            // nothing we can do here
        }

        hsv.setHorizontalScrollBarEnabled(false);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        generateNoteBar();

        /*
        scroll.setOnScrollStopListener(new OnScrollStopListener() {
            @Override
            public void onScrollStoped() {
                //get the center
                int center = scroll.getScrollX() + scroll.getWidth() / 2;
                LinearLayout linearLayout = ((LinearLayout)scroll.findViewById(R.id.llayoutfirst));
                int chilrenNum = linearLayout.getChildCount();
                for (int i = 0; i < chilrenNum; i++) {
                    View v = linearLayout.getChildAt(i);
                    if(v.getClass()!=TextView.class){
                        // you do no care about that view
                        continue;
                    }
                    int viewLeft = v.getLeft();
                    int viewWidth = v.getWidth();
                    if (center >= viewLeft && center <= viewLeft + viewWidth) {
                        Log.d(TAG, "CENTER THIS : " + ((viewLeft + viewWidth / 2) - center));
                        scroll.scrollBy((viewLeft + viewWidth / 2) - center, 0);
                        break;
                    }
                }
            }
        });
*/

        //dRadCircle = 2*Math.asin(x0*.9/r);
        //dRadStart = Math.PI/2 - dRadCircle/2;
        //r * Math.cos(ratio * dRadCircle + dRadStart) + x0;

/*
        final Handler handler = new Handler();
        Timer timer = new Timer();
        TimerTask doAsynchronousTask = new TimerTask() {
            @Override
            public void run() {
                handler.post(new Runnable() {
                    public void run() {
                        try {
                            iTime -= 5;
                            doSoundCalculation(iTime);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        };
        timer.schedule(doAsynchronousTask, 0, 1000);
  */
/*
        FragmentManager fm = getFragmentManager();
        mTaskFragment = (AudioProcessing) fm.findFragmentByTag(TAG_TASK_FRAGMENT);

        // If the Fragment is non-null, then it is currently being
        // retained across a configuration change.
        if (mTaskFragment == null) {
            mTaskFragment = new AudioProcessing();
            fm.beginTransaction().add(mTaskFragment, TAG_TASK_FRAGMENT).commit();
        }
        */
        detecting = false;
        handler = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message inputMessage) {
                //textView.setText(((SOUND) inputMessage.obj).toString());

                if (inputMessage.obj == null) {
                    return;
                }

                SoundNote sn = (SoundNote)inputMessage.obj;
                //((TextView)findViewById(R.id.text4)).setText(noteNames[n_norm]);

                if ( sn.getPitchInHz() < 1 ) {
                    return;
                }

                double cents = sn.getCents();

                // normalize the cents
                //double radPos = cents/50*(relPointer*180/Math.PI);
                // the cents are -50 to +50
                // normalize, now -1 to +1
                // drawView.changeVal(cents/50);
                // normalize the cents
                double radPos = cents/50*(relPointer*180/Math.PI);
                drawView.animate().rotation((float)radPos).setDuration(300).start();
                resetNoteColors();

                cents = Math.abs(cents);
                if ( cents > iRing1) {
                    tc.drawRings(1);
                } else if ( cents > iRing2 ) {
                    tc.drawRings(2);
                } else if ( cents > iRing3 ) {
                    tc.drawRings(3);
                } else if ( cents > iRing4 ) {
                    tc.drawRings(4);
                }else {
                    tc.drawRings(5);
                }

                int x, y;
                TextView t =(TextView)sa.get(sn.getNorm());

                if (t != null ) {
                    x = t.getLeft();
                    y = t.getTop();
                    t.setTextColor(Color.WHITE);
                    //t.invalidate();
                    hsv.scrollTo(x + t.getWidth()/2 - screenWidth/2, y);
                }

                text.setText(df.format(sn.getPitchInHz()) + " Hz");
                //text.setText(df.format(radPos));
                // check if the note changed
                if (lastN != sn.getN()) {
                    // update frequencies on the centview
                    double f1Tmp = Math.pow(10, (sn.getN()-1)*Math.log10(SoundNote.a))*SoundNote.f0;
                    double f3 = Math.pow(10, sn.getN()*Math.log10(SoundNote.a))*SoundNote.f0;

                    double f1 = Math.pow(10, 50d / 1200d * Math.log10(2)) * f1Tmp;
                    double f2 = Math.pow(10, 75d / 1200d * Math.log10(2)) * f1Tmp;

                    double f4 = Math.pow(10, 25d / 1200d * Math.log10(2)) * f3;
                    double f5 = Math.pow(10, 50d / 1200d * Math.log10(2)) * f3;

                    lastN = sn.getN();
                    cv.setText(df1.format(f1),df1.format(f2), df1.format(f3), df1.format(f4), df1.format(f5));
                    cv.invalidate();
                }
            }
        };

        detectionHandler = new SoundDetectionHandler(handler);

        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        // Use instance field for listener
        // It will not be gc'd as long as this instance is kept referenced
        listener = new SharedPreferences.OnSharedPreferenceChangeListener() {
            public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
                if (key.equals("prefNoteSystem")) {
                    switch (prefs.getString("prefNoteSystem", "0")) {
                        case "0":
                            noteNames = getResources().getStringArray(R.array.notes_de_sharp);
                            break;
                        case "1":
                            noteNames = getResources().getStringArray(R.array.notes_de_flat);
                            break;
                        case "2":
                            noteNames = getResources().getStringArray(R.array.notes_fr_sharp);
                            break;
                        case "3":
                            noteNames = getResources().getStringArray(R.array.notes_fr_flat);
                            break;
                        default:
                            noteNames = getResources().getStringArray(R.array.notes_de_sharp);
                            break;
                    }
                    /*
                    if ( prefs.getString("prefNoteSystem", "0").equals("0") ) {
                        noteNames = getResources().getStringArray(R.array.notes_de);
                    } else {
                        noteNames = getResources().getStringArray(R.array.notes_fr);
                    }*/
                    generateNoteBar();
                }
                if (key.equals("prefRing1")) {
                    iRing1 = prefs.getInt("prefRing1", iRing1);
                }
                if (key.equals("prefRing2")) {
                    iRing2 = prefs.getInt("prefRing2", iRing2);
                }
                if (key.equals("prefRing3")) {
                    iRing3 = prefs.getInt("prefRing3", iRing3);
                }
                if (key.equals("prefRing4")) {
                    iRing4 = prefs.getInt("prefRing4", iRing4);
                }
                if ( key.equals("prefRefNote")) {
                    SoundNote.f0 = Double.parseDouble(prefs.getString("prefRefNote", String.valueOf(SoundNote.f0)));
                }
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(listener);

        ImageView iv = (ImageView)findViewById(R.id.ivSettings);
        iv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(getBaseContext(), UserSettingActivity.class);
                startActivity(i);
            }
        });

    }



    @Override
    protected void onStart() {
        super.onStart();
        startDetection();
    }

    @Override
    public void onResume(){
        super.onResume();
        startDetection();
    }

    @Override
    public void onPause(){
        super.onPause();
        stopDetection();

    }

    @Override
    protected void onStop() {
        super.onStop();
        stopDetection();
    }
}
