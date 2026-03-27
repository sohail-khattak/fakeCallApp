package com.example.fakecallbycelebritieswithvoicerecording;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import com.example.fakecallbycelebritieswithvoicerecording.classes.TimePickerFragment;
import com.example.fakecallbycelebritieswithvoicerecording.databinding.ActivityCallScheduleBinding;

import java.util.Calendar;

public class CallScheduleActivity extends AppCompatActivity implements TimePickerDialog.OnTimeSetListener {
    private ActivityCallScheduleBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().getDecorView().setSystemUiVisibility(
//                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        getWindow().setNavigationBarColor(getResources().getColor(com.lw.internalmarkiting.R.color.colorPrimaryDark));

        binding = ActivityCallScheduleBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        drawOverOtherApps();
        binding.toolbar.setNavigationOnClickListener(v -> {
            onBackPressed();
        });
        //  nativeAddLoader();
        binding.btn15sec.setOnClickListener(view15 -> {
            startCallSchedule(2);
            closing();
        });
        binding.btn30sec.setOnClickListener(view14 -> {
            startCallSchedule(3);
            closing();

        });
        binding.btn1min.setOnClickListener(view13 -> {
            startCallSchedule(5);
            closing();

        });
        binding.btn5min.setOnClickListener(view12 -> {
            startCallSchedule(10);
            closing();
        });

        binding.btnSet.setOnClickListener(view16 -> {
            DialogFragment timePicker = new TimePickerFragment();
            timePicker.show(getSupportFragmentManager(), "time picker");


//            if (binding.txtTime.getVisibility() != View.VISIBLE) {
//                binding.txtTime.setVisibility(View.VISIBLE);
//                binding.btnSet.setText("OK");
//            } else {
//                try {
//                    String a = binding.time.getText().toString();
//                    int millis = Integer.parseInt(a);
//                    startCallSchedule(millis);
//                    closing();
//                } catch (NumberFormatException e) {
//                    binding.txtTime.setError("Invalid number");
//                    e.printStackTrace();
//                }
//            }
        });
    }


    private void drawOverOtherApps() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (!Settings.canDrawOverlays(getApplicationContext())) {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Permission Required")
                        .setMessage("This Function Required Overlay Permission to work properly")
                        .setCancelable(false)
                        .setNegativeButton("Cancel", (dialog, which) -> closing())
                        .setPositiveButton("Allow", (dialog, id) -> {
                            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                            startActivity(intent);
                            dialog.dismiss();
                        });
                AlertDialog alert = builder.create();
                alert.show();
                alert.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(Color.RED);
                alert.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.GREEN);
            }
        }
    }


    private void startCallSchedule(int additionalSeconds) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, AlertReceiver.class);
        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, PendingIntent.FLAG_IMMUTABLE);
        } else {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, 0);
        }
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, additionalSeconds);
        calendar.set(Calendar.SECOND, 0);
        if (Build.VERSION.SDK_INT >= 23)
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        else
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        Toast.makeText(this, "Call Scheduled", Toast.LENGTH_SHORT).show();
    }

    private void closing() {
        finish();
    }
//    private void nativeAddLoader() {
//
//        MobileAds.initialize(this, new OnInitializationCompleteListener() {
//            @Override
//            public void onInitializationComplete(InitializationStatus initializationStatus) {
//
//            }
//        });
//
//        AdLoader.Builder builder = new AdLoader.Builder(this, BuildConfig.NATIVE_AD_ID);
//        builder.forUnifiedNativeAd(new UnifiedNativeAd.OnUnifiedNativeAdLoadedListener() {
//            @Override
//            public void onUnifiedNativeAdLoaded(UnifiedNativeAd unifiedNativeAd) {
//                Log.d("ad load", "onUnifiedNativeAdLoaded: loaded");
////                binding.nativeFrame.removeAllViews();
////                binding.nativeFrame.setVisibility(View.VISIBLE);
////                binding.nativeFrame.setNativeAd(unifiedNativeAd);
//
//            }
//        });
//        AdLoader adLoader = builder.build();
//        AdRequest adRequest = new AdRequest.Builder().build();
//        adLoader.loadAd(adRequest);
//    }


    @Override
    protected void onRestart() {
        drawOverOtherApps();
        super.onRestart();
    }

    @Override
    public void onTimeSet(android.widget.TimePicker timePicker, int i, int i1) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, i);
        calendar.set(Calendar.MINUTE, i1);
        calendar.set(Calendar.SECOND, 0);
        startCalling(calendar);
    }

    private void startCalling(Calendar calendar) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, AlertReceiver.class);
        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        } else {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, PendingIntent.FLAG_IMMUTABLE);
        }
        if (Build.VERSION.SDK_INT >= 23)
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        else
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        Toast.makeText(this, "Call Scheduled", Toast.LENGTH_SHORT).show();
    }
}