package com.example.fakecallbycelebritieswithvoicerecording;

import static com.example.fakecallbycelebritieswithvoicerecording.CallerInfoActivity.SHARE_PREF;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.strictmode.FragmentStrictMode;

import com.example.fakecallbycelebritieswithvoicerecording.Activities.CallLogActivity;
import com.example.fakecallbycelebritieswithvoicerecording.Activities.DialerActivity;
import com.example.fakecallbycelebritieswithvoicerecording.Activities.WhatsAppCallActivity;
import com.example.fakecallbycelebritieswithvoicerecording.classes.PreferencesSetting;
import com.example.fakecallbycelebritieswithvoicerecording.databinding.ActivityMainBinding;
import com.google.android.gms.ads.MobileAds;
import com.google.android.material.navigation.NavigationView;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.lw.internalmarkiting.ads.InterstitialHelper;
import com.squareup.seismic.ShakeDetector;

import java.util.Calendar;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, ShakeDetector.Listener {

    private static final String SWITCH_SHAKE = "shake to make call";
    private DrawerLayout drawer;
    private AlertDialog alert;
    private Button button, closeBtn;
    private ActivityMainBinding binding;
    private long timeLeft;
    private Handler handler;
    private Runnable runnable;
    private SharedPreferences sp;
    private boolean isTimerRunning = false;
    private ConsentInformation consentInformation;
    // Use an atomic boolean to initialize the Google Mobile Ads SDK and load ads once.
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GDPR(this);
//            getWindow().setDecorFitsSystemWindows(false);


//        getWindow().getDecorView().setSystemUiVisibility(
//                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        getWindow().setNavigationBarColor(getResources().getColor(R.color.colorPrimaryDark));
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

//        AudienceNetworkAds.initialize(this);
//        MobileAds.initialize(this, new OnInitializationCompleteListener() {
//            @Override
//            public void onInitializationComplete(InitializationStatus initializationStatus) {
        // Start loading ads here...
//            }
//        });
        sp = getSharedPreferences(SHARE_PREF, MODE_PRIVATE);

        NavigationDrawer();
        //     askPermission();
        ShakeDetector shakeDetector = new ShakeDetector(this);
        SensorManager s = (SensorManager) getSystemService(SENSOR_SERVICE);
        shakeDetector.start(s);
        binding.btnThemes.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ThemeActivity.class)));
        binding.makeCallNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startCall(MainActivity.this);
            }
        });
        binding.btnCallerInfo.setOnClickListener(view12 -> btnCallerInfo());
        binding.btnSchedule.setOnClickListener(view13 -> {
            InterstitialHelper.showAd(MainActivity.this, null);
            btnSchedule();

        });
        binding.btnSetting.setOnClickListener(view1 -> {
            openSetting();
        });
        binding.btnCallLog.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CallLogActivity.class));
        });
        unseenAd();

        dialerActivityAnim(binding);
    }

    private void dialerActivityAnim(ActivityMainBinding binding) {
        binding.btnDialPad.setOnClickListener(view1 -> {

            startActivity(new Intent(MainActivity.this, DialerActivity.class));
        });

    }

//    private void askPermission() {
//        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
//            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 5);
//
//        }
//    }

    private void NavigationDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle(null);

        drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        navigationView.setNavigationItemSelectedListener(this);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_Close){
            @Override
            public void onDrawerOpened(View drawerView) {
                super.onDrawerOpened(drawerView);
            }

            @Override
            public void onDrawerClosed(View drawerView) {
                super.onDrawerClosed(drawerView);
            }
        };
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_hmaberger_icon);
    }

    private void openSetting() {

        Intent intent = new Intent(MainActivity.this, SettingActivity.class);
        startActivity(intent);
    }

    private void startCallSchedule() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, AlertReceiver.class);
//        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, PendingIntent.FLAG_UPDATE_CURRENT);
        } else {
            pendingIntent = PendingIntent.getBroadcast(this, 0, i, PendingIntent.FLAG_IMMUTABLE);
        }
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.SECOND, 0);
        alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
    }

    private void btnSchedule() {
        Intent intent = new Intent(MainActivity.this, CallScheduleActivity.class);
        startActivity(intent);
    }

    private void btnCallerInfo() {
        Intent intent = new Intent(MainActivity.this, CallerInfoActivity.class);
        startActivity(intent);

    }

    private void startCall(Context context) {
        if (!isTimerRunning) {
            isTimerRunning = true;
            timeLeft = 5000;
            binding.textTimer.setVisibility(View.VISIBLE);
            new CountDownTimer(timeLeft, 1000) {
                @Override
                public void onTick(long l) {
                    timeLeft = l;
                    int a = (int) l / 1000;
                    String timeLeft = "Receiving Call in 0" + a;
                    binding.textTimer.setText(timeLeft);
                }

                @Override
                public void onFinish() {
                    binding.textTimer.setVisibility(View.INVISIBLE);
                    isTimerRunning = false;
                    Intent intent;
                    if (sp.getInt("theme", 3) == 5) {
                        intent = new Intent(context, WhatsAppCallActivity.class);
                    } else {
                        intent = new Intent(context, CallScreenActivity.class);
                    }
                    startActivity(intent);
                }
            }.start();
        }


    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    public void hearShake() {
        SharedPreferences sharedPreferences = getSharedPreferences(SHARE_PREF, MODE_PRIVATE);
        if (sharedPreferences.getBoolean(SWITCH_SHAKE, false)) {
            startCallSchedule();
        }
    }


    @Override
    public void onBackPressed() {
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            Intent intent = new Intent(MainActivity.this, QuitActivity.class);
            startActivity(intent);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.nav_setting)
            openSetting();
        else if (item.getItemId() == R.id.privacy_policy) {
            Intent intent = new Intent(MainActivity.this, PrivacyPolicyActivity.class);
            startActivity(intent);
        } else if (item.getItemId() == R.id.rate_us) {
            final String appPackageName = getPackageName(); // getPackageName() from Context or Activity object
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + appPackageName)));
            } catch (android.content.ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
            }
        } else if (item.getItemId() == R.id.quit) {
            Intent i = new Intent(MainActivity.this, QuitActivity.class);
            startActivity(i);
        } else if (item.getItemId() == R.id.other_apps) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=pub:Rose+Flower+Technologiz")));
            } catch (android.content.ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/developer?id=Rose+Flower+Technologiz")));
            }
        } else if (item.getItemId() == R.id.share_app) {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT,
                    "Hey check out my app at: https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID);
            sendIntent.setType("text/plain");
            startActivity(Intent.createChooser(sendIntent, "Choose One"));
        } else if (item.getItemId() == R.id.caller_info)
            btnCallerInfo();

        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    private void unseenAd() {
        LayoutInflater inflater = getLayoutInflater();
        View view1 = inflater.inflate(R.layout.unseen_ad_layout, null);
        button = view1.findViewById(R.id.btn_download);
        CheckBox checkBox = view1.findViewById(R.id.checkbox_ad);
        closeBtn = view1.findViewById(R.id.btn_close);
        if (PreferencesSetting.getAdShowing()) {

            runnable = () -> {
                final AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                builder.setCancelable(false);
                builder.setView(view1);
                alert = builder.create();
                alert.show();
            };
            handler = new Handler();
            handler.postDelayed(runnable, 2500);
        }
        checkBox.setOnClickListener(view -> {
            PreferencesSetting.setAdShowing(!checkBox.isChecked());
        });
        button.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.unseenmessenger")));
            } catch (android.content.ActivityNotFoundException e) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.unseenmessenger")));
            }
        });

        closeBtn.setOnClickListener(v -> {
            alert.dismiss();
        });

    }

    @Override
    protected void onDestroy() {
        if (handler != null)
            handler.removeCallbacks(runnable);
        super.onDestroy();
    }
    private void GDPR(Activity activity) {
// Set tag for under age of consent. false means users are not under age
        // of consent.
        ConsentDebugSettings debugSettings = new ConsentDebugSettings.Builder(this)
                .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
//                .addTestDeviceHashedId("ba56b882-4dc0-4198-8110-2888f2b6eee9")
                .addTestDeviceHashedId("f5055eb9-dced-4bf6-b525-26d26feaOe61")
                .build();



        ConsentRequestParameters params = new ConsentRequestParameters
                .Builder()
                .setConsentDebugSettings(debugSettings)
//                .setTagForUnderAgeOfConsent(false)
                .build();

        consentInformation = UserMessagingPlatform.getConsentInformation(this);
        consentInformation.requestConsentInfoUpdate(
                activity,
                params,
                (ConsentInformation.OnConsentInfoUpdateSuccessListener) () -> {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                            activity,
                            (ConsentForm.OnConsentFormDismissedListener) loadAndShowError -> {


                                // Consent has been gathered.
                                if (consentInformation.canRequestAds()) {
                                    initializeMobileAdsSdk();
                                }
                            });
                },
                (ConsentInformation.OnConsentInfoUpdateFailureListener) requestConsentError -> {
                    // Consent gathering failed.

                });

    }

    private void initializeMobileAdsSdk() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return;
        }

        // Initialize the Google Mobile Ads SDK.
        MobileAds.initialize(this);

    }
}
