package com.example.fakecallbycelebritieswithvoicerecording;

import static com.example.fakecallbycelebritieswithvoicerecording.CallerInfoActivity.IMAGE_LOCAL;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.CONTACT_NO;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.IMAGE;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.NAME_CALLER;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.PATH;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.SHARE_PREF;
import static com.example.fakecallbycelebritieswithvoicerecording.classes.Constants.SWITCH_VIBRATE;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BlendMode;
import android.graphics.BlendModeColorFilter;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.daimajia.androidanimations.library.Techniques;
import com.daimajia.androidanimations.library.YoYo;
import com.example.fakecallbycelebritieswithvoicerecording.RoomDB.CallDetails;
import com.example.fakecallbycelebritieswithvoicerecording.RoomDB.Repository;
import com.example.fakecallbycelebritieswithvoicerecording.classes.PlayAudio;
import com.example.fakecallbycelebritieswithvoicerecording.classes.VibrateThread;
import com.example.fakecallbycelebritieswithvoicerecording.databinding.ActivityCallScreenBinding;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

import timber.log.Timber;

public class CallScreenActivity extends AppCompatActivity {


    private final CallDetails callDetails = new CallDetails();
    private final VibrateThread thread = new VibrateThread();
    private final PlayAudio playAudio = new PlayAudio();
    private ActivityCallScreenBinding binding;
    private volatile boolean vibrate = false;
    private PowerManager.WakeLock mWakeLock;
    private PowerManager mPowerManager;
    private SharedPreferences sharedPreferences;
    private SensorEventListener sensorEventListener;
    private Ringtone r;
    private View decorView;
    private SensorManager sensorManager;
    private Sensor proximitySensor;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 27) {
            this.setShowWhenLocked(true);
            this.setTurnScreenOn(true);
            Timber.d("onCreate: screen off call");
        } else {
            this.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    | WindowManager.LayoutParams.FLAG_FULLSCREEN
                    | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        decorView = getWindow().getDecorView();
        decorView.setOnSystemUiVisibilityChangeListener(i -> {
            if (i == 0) {
                decorView.setSystemUiVisibility(hideSystemBars());
            }
        });
        binding = ActivityCallScreenBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        callDetails.setTime(System.currentTimeMillis());
        getContactName();
        themeSelect();
        ringtoneManager();
        animationsReceiveReject();
        binding.btnEndCall.setOnClickListener(view1 -> endCall());
        boolean vibrate = sharedPreferences.getBoolean(SWITCH_VIBRATE, true);
        if (vibrate) {
            startThread(view);
        }
        binding.btnReceive.setOnTouchListener(new OnSwipeTouchListener(CallScreenActivity.this) {
            @Override
            public void onSwipeRight() {
                super.onSwipeRight();
                binding.deltaRelative.setVisibility(View.VISIBLE);
                ReceiveCall();
            }
        });
        binding.btnReject.setOnTouchListener(new OnSwipeTouchListener(CallScreenActivity.this) {
            @Override
            public void onSwipeLeft() {
                super.onSwipeLeft();
                callDetails.setReceived(false);
                rejectCall();
            }
        });
        binding.speaker.setOnClickListener(view12 -> speakerButton());
    }
    private void ringtoneManager() {
        try {
            Uri notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            r = RingtoneManager.getRingtone(this, notification);
            r.play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void speakerButton() {

        boolean speaker = playAudio.speakerButton();
        if (speaker) {
            binding.speaker.setImageResource(R.drawable.ic_speaker_on);
        } else {
            binding.speaker.setImageResource(R.drawable.ic_speaker_svg);
        }
    }

    private void animationsReceiveReject() {
        YoYo.with(Techniques.SlideInRight)
                .duration(900)
                .repeat(150)
                .playOn(binding.acceptIc);
        YoYo.with(Techniques.SlideInLeft)
                .duration(900)
                .repeat(150)
                .playOn(binding.rejectIc);
    }


    private void endCall() {
        callDetails.setCallTimer(binding.chronometer.getText().toString());
        callDetails.setReceived(true);
        if (binding.chronometer.isActivated()) {
            binding.chronometer.stop();
        }
        binding.deltaRelative.setVisibility(View.INVISIBLE);
        binding.chronometer.setVisibility(View.INVISIBLE);
        binding.txtIncoming.setVisibility(View.VISIBLE);
        playAudio.endCall();
        rejectCall();

        if (mWakeLock != null) {
            try {
                mWakeLock.release();
            } catch (Exception ignored) {
            }
        }
        if (proximitySensor != null) {
            sensorManager.unregisterListener(sensorEventListener, proximitySensor);
        }

    }

    private void getContactName() {
        sharedPreferences = getSharedPreferences(SHARE_PREF, MODE_PRIVATE);
        binding.txtNameCaller.setText(sharedPreferences.getString(NAME_CALLER, "Girl Friend"));
        binding.txtNo.setText(sharedPreferences.getString(CONTACT_NO, "(0x0)-0xx0-x0"));
        String stringImage = sharedPreferences.getString(IMAGE, null);
        int pathInt = sharedPreferences.getInt(IMAGE_LOCAL, 1);
        Timber.d("onActivitycallscreen:uri=  %s", pathInt);
        if (stringImage != null) {
            Timber.d("onActivitycallscreen:path=  %s", stringImage);
            Bitmap b = null;
            try {
                File f = new File(stringImage, "caller.jpg");
                b = BitmapFactory.decodeStream(new FileInputStream(f));
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
//            Uri image = Uri.parse(stringImage);
//            Timber.d("onActivitycallscreen:uri=  %s", image);
            Glide.with(CallScreenActivity.this).load(stringImage).circleCrop().into(binding.imgContact);
            callDetails.setImageAddress(stringImage);
        } else if (pathInt != 1) {
            Glide.with(CallScreenActivity.this).load(pathInt).circleCrop().into(binding.imgContact);
            callDetails.setImageAddress(String.valueOf(pathInt));
        } else {
            Glide.with(CallScreenActivity.this).load(R.drawable.girlfriend).circleCrop().into(binding.imgContact);
            callDetails.setImageAddress(String.valueOf(R.drawable.girlfriend));
        }
    }

//    private Bitmap decodeBase64(String stringImage) {
//        byte[] decodedByte = Base64.decode(stringImage, 0);
//        return BitmapFactory
//                .decodeByteArray(decodedByte, 0, decodedByte.length);
//    }

    @Override
    protected void onDestroy() {
        playAudio.onFinish();
        vibrate = true;
        if (mWakeLock != null) {
            if (mWakeLock.isHeld()) {
                try {
                    mWakeLock.release();
                    sensorManager = null;
                } catch (Exception ignored) {

                }
            }
        }
        if (sensorManager != null) {
            sensorManager.unregisterListener(sensorEventListener, proximitySensor);
        }
        super.onDestroy();
    }

    private void ReceiveCall() {
        thread.interrupt();
        vibrate = true;
        r.stop();
        binding.txtIncoming.setVisibility(View.INVISIBLE);
        binding.chronometer.setVisibility(View.VISIBLE);
        binding.txtSendMessage.setVisibility(View.INVISIBLE);
        binding.chronometer.setBase(SystemClock.elapsedRealtime());
        binding.chronometer.start();
        Invisible();
        binding.btnEndCall.setVisibility(View.VISIBLE);
        playAudio();
        ScreenOffNearHead();
    }

    private void ScreenOffNearHead() {
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        sensorEventListener = new SensorEventListener() {
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            @Override
            public void onSensorChanged(SensorEvent sensorEvent) {
                if (sensorEvent.values[0] < proximitySensor.getMaximumRange()) {
                    mPowerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    mWakeLock = mPowerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "tag:");

                    // mWakeLock.acquire();
                    mWakeLock.acquire(10 * 60 * 1000L /*10 minutes*/);
                }
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int i) {

            }
        };
        sensorManager.registerListener(sensorEventListener, proximitySensor, 2 * 1000 * 1000);
    }

    private void playAudio() {
        String path = sharedPreferences.getString(PATH, null);
        playAudio.playAudio(path, this);

    }

    private void Invisible() {
        binding.acceptIc.setVisibility(View.INVISIBLE);
        binding.rejectIc.setVisibility(View.INVISIBLE);
        binding.btnReceive.setVisibility(View.INVISIBLE);
        binding.btnReject.setVisibility(View.INVISIBLE);
    }

    public void startThread(View view) {
        thread.start();
    }

    public void rejectCall() {
        thread.interrupt();
        vibrate = true;
        r.stop();
        Invisible();
        binding.btnEndCall.setVisibility(View.VISIBLE);
        binding.txtSendMessage.setVisibility(View.INVISIBLE);
        binding.txtIncoming.setTextColor(Color.RED);
        binding.txtIncoming.setText(R.string.callEnded);
        colorChange();

        callDetails.setCallerName(sharedPreferences.getString(NAME_CALLER, "Girl Friend"));
        callDetails.setPhoneNo(sharedPreferences.getString(CONTACT_NO, "0364-256-4785"));

        Repository repository = new Repository(getApplicationContext());
        repository.addCall(callDetails);
        final Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(this::finish, 1500);
    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private int hideSystemBars() {
        return View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
    }

    @Override
    public void onBackPressed() {
    }

    private void themeSelect() {


        if (sharedPreferences.getInt("theme", 3) == 1) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.bluetooth.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addNotes.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addCall.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.mute.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.keypad.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
            } else {
                binding.speaker.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.bluetooth.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addNotes.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addCall.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.mute.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.keypad.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
            }
        }
        if (sharedPreferences.getInt("theme", 3) == 2) {
            binding.chronometer.setTextColor(Color.DKGRAY);
            binding.txtIncoming.setTextColor(Color.DKGRAY);
            binding.txtNameCaller.setTextColor(Color.DKGRAY);
            binding.txtNo.setTextColor(Color.DKGRAY);
            binding.txtSpeaker.setTextColor(Color.DKGRAY);
            binding.txtBlue.setTextColor(Color.DKGRAY);
            binding.txtNotes.setTextColor(Color.DKGRAY);
            binding.txtAddCall.setTextColor(Color.DKGRAY);
            binding.txtMute.setTextColor(Color.DKGRAY);
            binding.txtKeypad.setTextColor(Color.DKGRAY);
            binding.txtSendMessage.setTextColor(Color.DKGRAY);
            binding.callScreen.setBackgroundColor(Color.WHITE);

            //   binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE,BlendMode.SRC_ATOP));
        }
        if (sharedPreferences.getInt("theme", 3) == 3) {
            binding.acceptIc.setImageResource(R.drawable.ic_accept);
            binding.rejectIc.setImageResource(R.drawable.ic_reject);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.bluetooth.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addNotes.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addCall.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.mute.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.keypad.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
            } else {
                binding.speaker.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.bluetooth.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addNotes.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addCall.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.mute.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.keypad.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
            }
            binding.callScreen.setBackgroundResource(R.drawable.gradient2_call_bg);
            if (binding.btnEndCall.getVisibility() == View.INVISIBLE) {
                final Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(() -> {
                    //   Log.d(TAG, "playAudio: null");
                    try {
                        binding.callScreen.setBackgroundResource(R.drawable.gradient_call_bg);
                    } catch (Exception ignored) {

                    }

                }, 2000);

            }
        }
        if (sharedPreferences.getInt("theme", 3) == 4) {
            binding.acceptIc.setImageResource(R.drawable.ic_accept);
            binding.rejectIc.setImageResource(R.drawable.ic_reject);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.bluetooth.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addNotes.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.addCall.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.mute.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
                binding.keypad.setColorFilter(new BlendModeColorFilter(Color.WHITE, BlendMode.SRC_ATOP));
            } else {
                binding.speaker.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.bluetooth.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addNotes.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.addCall.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.mute.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
                binding.keypad.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_ATOP);
            }
            binding.callScreen.setBackgroundResource(R.drawable.gradient4_call_bg);

        }

    }

    private void colorChange() {
        if (sharedPreferences.getInt("theme", 3) == 1)
            binding.callScreen.setBackgroundColor(Color.DKGRAY);
        if (sharedPreferences.getInt("theme", 3) == 2) {
            binding.callScreen.setBackgroundColor(Color.LTGRAY);
            //   binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE,BlendMode.SRC_ATOP));
        }
        if (sharedPreferences.getInt("theme", 3) == 3) {
            binding.callScreen.setBackgroundResource(R.drawable.gradient3_call_bg);
            //   binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE,BlendMode.SRC_ATOP));
        }
        if (sharedPreferences.getInt("theme", 3) == 4) {
            binding.callScreen.setBackgroundResource(R.drawable.gradient5_call_bg);
            //   binding.speaker.setColorFilter(new BlendModeColorFilter(Color.WHITE,BlendMode.SRC_ATOP));
        }
    }

//    class VibrateThread extends Thread {
//
//        @Override
//        public void run() {
//            final Vibrator v = (Vibrator)
//                    CallScreenActivity.this.getSystemService(Context.VIBRATOR_SERVICE);
//            while (!vibrate) {
//                v.vibrate(1000);
//                if (vibrate) {
//                    return;
//                }
//
//                v.vibrate(1000);
//
//                if (vibrate) {
//                    return;
//                }
//                try {
//                    Thread.sleep(2000);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//            }
//        }
//    }
}

