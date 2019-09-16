package de.envire.jwankel.pitchtuner;

import android.app.Activity;
import android.app.Fragment;
import android.content.Context;
import android.media.AudioRecord;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import java.util.Timer;
import java.util.TimerTask;

import be.tarsos.dsp.AudioDispatcher;
import be.tarsos.dsp.AudioEvent;
import be.tarsos.dsp.AudioProcessor;
import be.tarsos.dsp.io.android.AudioDispatcherFactory;
import be.tarsos.dsp.pitch.PitchDetectionHandler;
import be.tarsos.dsp.pitch.PitchDetectionResult;
import be.tarsos.dsp.pitch.PitchProcessor;

/**
 * Created by 10142017 on 23/09/2016.
 */
public class AudioProcessing extends Fragment {
    boolean mReady = false;
    boolean mQuiting = false;

    static int freq = 22050;
    AudioDispatcher dispatcher = null;
    private TaskCallbacks mCallbacks;

    Activity ac;

    int iTime = 440;
    Thread mThread;

    interface TaskCallbacks {
        void doSoundCalculation(float pitchInHz);
    }

/*
    final Thread mThread = new Thread() {
        @Override
        public void run() {

            // This thread runs almost forever.
            while (true) {

                // Update our shared state with the UI.
                synchronized (this) {
                    // Our thread is stopped if the UI is not ready
                    // or it has completed its work.
                    while (!mReady) {
                        if (mQuiting) {
                            return;
                        }
                        try {
                            wait();
                        } catch (InterruptedException e) {
                        }
                    }

                    // Now update the progress.  Note it is important that
                    // we touch the progress bar with the lock held, so it
                    // doesn't disappear on us.

                }

            }
        }
    };
*/
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);

        if (context instanceof Activity){
            ac = (Activity) context;
            mCallbacks = (TaskCallbacks) (Activity) context;
        }
    }

    @Override
    public void onAttach(Activity a) {
        super.onAttach(a);
        ac = a;
        mCallbacks = (TaskCallbacks) a;
    }

    //@Override
    protected void doSoundCalculation(float pitchInHz) {
        if (mCallbacks != null) {
            mCallbacks.doSoundCalculation(pitchInHz);
        }
    }

    /**
     * Fragment initialization.  We way we want to be retained and
     * start our thread.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Tell the framework to try to keep this fragment around
        // during a configuration change.
        setRetainInstance(true);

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
            }
        }

        PitchDetectionHandler pdh = new PitchDetectionHandler() {
            @Override
            public void handlePitch(PitchDetectionResult result, AudioEvent e) {
                final float pitchInHz = result.getPitch();
                Log.d("AudioProcessor", "PitchDetectionHandler reached");

                if ( mReady ) {
                    ac.runOnUiThread(new Runnable() {
                        //new Runnable() {
                        @Override
                        public void run() {
                            Log.d("AudioProcessor", "run: received pitch: " + pitchInHz);
                            //android.os.Debug.waitForDebugger();
                            //iTime -= 5;
                            //doSoundCalculation(iTime);
                            if (pitchInHz > 1) {
                                doSoundCalculation(pitchInHz);
                            } else {
                                //tc.drawRings(0);
                            }
                        }
                    });
                }
            }
        };
        if (dispatcher != null && var3 > 0) {
            // 7680
            AudioProcessor p = new PitchProcessor(PitchProcessor.PitchEstimationAlgorithm.FFT_YIN, freq, var3, pdh);
            dispatcher.addAudioProcessor(p);
            mThread = new Thread(dispatcher, "Audio Dispatcher");
            mThread.start();
            Log.d("AudioProcessing", "onCreate: audio dispatcher started");
            //Toast.makeText(this, "Audio Dispatcher started.", Toast.LENGTH_SHORT).show();
        } else {
            Log.d("AudioProcessor", "dispatcher null or var3 = 0");
        }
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
        //timer.schedule(doAsynchronousTask, 0, 1000);
*/

        // Start up the worker thread.
        //mThread.start();
    }

    /**
     * This is called when the Fragment's Activity is ready to go, after
     * its content view has been installed; it is called both after
     * the initial fragment creation and after the fragment is re-attached
     * to a new activity.
     */
    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // We are ready for our thread to go.
        if (mThread != null) {
            synchronized (mThread) {
                mReady = true;
                mThread.notify();
            }
        }
    }

    /**
     * This is called when the fragment is going away.  It is NOT called
     * when the fragment is being propagated between activity instances.
     */
    @Override
    public void onDestroy() {
        // Make the thread go away.
        if (mThread != null) {
            synchronized (mThread) {
                mReady = false;
                mQuiting = true;
                mThread.notify();
            }
        }
        super.onDestroy();
    }

    /**
     * This is called right before the fragment is detached from its
     * current activity instance.
     */
    @Override
    public void onDetach() {
        // This fragment is being detached from its activity.  We need
        // to make sure its thread is not going to touch any activity
        // state after returning from this function.
        if (mThread != null) {
            synchronized (mThread) {
/*            drawView = null;
            text = null;
            hsv = null;
            tc = null;
*/
                dispatcher.stop();

                mReady = false;
                mThread.notify();
            }
        }

        super.onDetach();
        mCallbacks = null;
    }

    /**
     * API for our UI to restart the progress thread.
     */
    public void restart() {
        if (mThread != null) {
            synchronized (mThread) {
                mThread.notify();
            }
        }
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

}
