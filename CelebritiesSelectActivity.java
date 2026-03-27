package com.example.fakecallbycelebritieswithvoicerecording;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.fakecallbycelebritieswithvoicerecording.classes.Methods;
import com.example.fakecallbycelebritieswithvoicerecording.databinding.ActivityCelebraitiesSelectBinding;
import com.lw.internalmarkiting.ads.InterstitialHelper;

public class CelebritiesSelectActivity extends AppCompatActivity {
    ActivityCelebraitiesSelectBinding binding;
    private int bp;
    private String name, phone_no;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        getWindow().getDecorView().setSystemUiVisibility(
//                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
//                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

        getWindow().setStatusBarColor(getResources().getColor(R.color.colorPrimary));
        getWindow().setNavigationBarColor(getResources().getColor(R.color.colorPrimaryDark));
        binding = ActivityCelebraitiesSelectBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());
        binding.btnRonaldo.setOnClickListener(v -> {
            selectCeleb(1);
            intentForStart();
        });
        binding.btnMessi.setOnClickListener(v -> {
            selectCeleb(2);
            intentForStart();
        });
        binding.btnKendall.setOnClickListener(v -> {
            selectCeleb(3);
            intentForStart();
        });
        binding.btnBiden.setOnClickListener(v -> {
            selectCeleb(4);
            intentForStart();
        });
        binding.btnKohli.setOnClickListener(v -> {
            selectCeleb(5);
            intentForStart();
        });
        binding.btnBaber.setOnClickListener(v -> {
            selectCeleb(6);
            intentForStart();

        });

        binding.btnBaber.setTitle("bjdsbfsjbfj");
        binding.btnBaber.setIcon(Methods.babar);
        binding.btnRonaldo.setIcon(Methods.cr7);
        binding.btnDeepika.setIcon(Methods.depika);
        binding.btnKohli.setIcon(Methods.virat);

        binding.btnBoyfriend.setOnClickListener(v -> {
            selectCeleb(7);
            intentForStart();
        });
        binding.btnGirlfriend.setOnClickListener(v -> {
            selectCeleb(8);
            intentForStart();
        });
        binding.btnMom.setOnClickListener(v -> {
            selectCeleb(10);
            intentForStart();
        });
        binding.btnDad.setOnClickListener(v -> {
            selectCeleb(9);
            intentForStart();
        });
        binding.btnDicaprio.setOnClickListener(v -> {
            selectCeleb(11);
            intentForStart();
        });
        binding.btnDeepika.setOnClickListener(v -> {
            selectCeleb(12);
            intentForStart();
        });
        binding.btnUndertaker.setOnClickListener(v -> {
            selectCeleb(13);
            intentForStart();
        });
        binding.btnRoman.setOnClickListener(v -> {
            selectCeleb(14);
            intentForStart();
        });
        binding.btnNadal.setOnClickListener(v -> {
            selectCeleb(15);
            intentForStart();
        });
        binding.btnFederer.setOnClickListener(v -> {
            selectCeleb(16);
            intentForStart();
        });
    }


    private void intentForStart() {
        final Intent intent = new Intent();
        intent.putExtra(CallerInfoActivity.name1, name);
        intent.putExtra(CallerInfoActivity.phone_no, phone_no);
        intent.putExtra(CallerInfoActivity.image_address, bp);
        InterstitialHelper.showAd(this, null);
        setResult(RESULT_OK, intent);
        finish();

    }

    private void selectCeleb(int i) {
        switch (i) {
            case 1:
                name = "C.Ronaldo";
                phone_no = "Private No";
                bp = 10;
                break;
            case 2:
                name = "L.Messi";
                phone_no = "Private No";
//                bp = R.drawable.messi;
                break;
            case 3:
                name = "Kandell Jenner";
                phone_no = "Private No";
//                bp = R.drawable.kandell;
                break;
            case 4:
                name = "Joe Biden";
                phone_no = "Private Number";
//                bp = R.drawable.biden;
                break;
            case 5:
                name = "V.Kohli";
                phone_no = "Private No";
//                bp = R.drawable.virat;
                break;
            case 6:
                name = "Babar Azam";
                phone_no = "Private No";
                bp = 2;
                break;
            case 7:
                name = "Boy Friend";
                phone_no = "Private No";
//                bp = R.drawable.boyfriend;
                break;
            case 8:
                name = "Girl Friend";
                phone_no = "Private No";
//                bp = R.drawable.girlfriend;
                break;
            case 9:
                name = "Dad";
                phone_no = "Private No";
                bp = R.drawable.dad;
                break;
            case 10:
                name = "MOM";
                phone_no = "Private No";
//                bp = R.drawable.mom;
                break;
            case 11:
                name = "Leonardo Dicaprio";
                phone_no = "Private No";
//                bp = R.drawable.decprio;
                break;
            case 12:
                name = "Deepika Padukone";
                phone_no = "Private No";
                bp = 3;
                break;
            case 13:
                name = "The Undertaker";
                phone_no = "Private No";
//                bp = R.drawable.undertaker;
                break;
            case 14:
                name = "Roman Reigns";
                phone_no = "Private No";
//                bp = R.drawable.roman;
                break;
            case 15:
                name = "Rafael Nadal";
                phone_no = "Private No";
//                bp = R.drawable.nadal;
                break;
            case 16:
                name = "Roger Rederer";
                phone_no = "Private No";
//                bp = R.drawable.federer;
                break;

        }
    }
}