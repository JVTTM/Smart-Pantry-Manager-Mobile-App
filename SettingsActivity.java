package com.example.smartpantry;

import android.content.*;
import android.os.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        setTitle("Settings");
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        SwitchMaterial sw = findViewById(R.id.swExpiry);
        sw.setChecked(prefs.getBoolean("expiry_alerts", true));
        sw.setOnCheckedChangeListener((CompoundButton v, boolean on) ->
                prefs.edit().putBoolean("expiry_alerts", on).apply());
        NavHelper.setup(this, R.id.nav_settings);
    }
}
