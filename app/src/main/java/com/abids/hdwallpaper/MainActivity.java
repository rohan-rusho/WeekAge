package com.abids.hdwallpaper;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText inputBirthdate;
    private AppCompatButton btnCalculateWeeks, btnCopyResult, btnShareResult, btnReset;
    private CardView resultCardWeekAge;
    private TextView textWeekAgeResult;

    private String weekAgeResultStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputBirthdate = findViewById(R.id.inputBirthdate);
        btnCalculateWeeks = findViewById(R.id.btnCalculateWeeks);
        btnCopyResult = findViewById(R.id.btnCopyResult);
        btnShareResult = findViewById(R.id.btnShareResult);
        btnReset = findViewById(R.id.btnReset);
        resultCardWeekAge = findViewById(R.id.resultCardWeekAge);
        textWeekAgeResult = findViewById(R.id.textWeekAgeResult);

        btnCalculateWeeks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWeekAge();
            }
        });

        btnCopyResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShareResult.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });
    }

    private void calculateWeekAge() {
        String birthdateStr = inputBirthdate.getText().toString().trim();
        if (TextUtils.isEmpty(birthdateStr)) {
            Toast.makeText(this, "Please enter your birthdate!", Toast.LENGTH_SHORT).show();
            return;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Date birthdate;
        try {
            birthdate = sdf.parse(birthdateStr);
        } catch (ParseException e) {
            Toast.makeText(this, "Invalid date format! Use YYYY-MM-DD.", Toast.LENGTH_SHORT).show();
            return;
        }
        Date today = new Date();
        if (birthdate.after(today)) {
            Toast.makeText(this, "Birthdate can't be in the future!", Toast.LENGTH_SHORT).show();
            return;
        }
        long diffMillis = today.getTime() - birthdate.getTime();
        long weeks = TimeUnit.MILLISECONDS.toDays(diffMillis) / 7;

        weekAgeResultStr = "You are " + weeks + " weeks old.";

        textWeekAgeResult.setText(weekAgeResultStr);
        resultCardWeekAge.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (TextUtils.isEmpty(weekAgeResultStr)) {
            Toast.makeText(this, "Nothing to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WeekAge Result", weekAgeResultStr);
        if (clipboard != null) {
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareResult() {
        if (TextUtils.isEmpty(weekAgeResultStr)) {
            Toast.makeText(this, "Nothing to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, weekAgeResultStr + " (via WeekAge!)");
        startActivity(Intent.createChooser(shareIntent, "Share WeekAge Result"));
    }

    private void resetAll() {
        inputBirthdate.setText("");
        weekAgeResultStr = "";
        textWeekAgeResult.setText("Your age in weeks will appear here!");
        resultCardWeekAge.setVisibility(View.GONE);
    }
}