package com.example.smartpantry;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavHelper {
    public static void setup(Activity a, int selectedId) {
        BottomNavigationView nav = a.findViewById(R.id.bottomNav);
        nav.setSelectedItemId(selectedId);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == selectedId) return true;
            Class<?> target = id == R.id.nav_pantry ? PantryListActivity.class
                    : id == R.id.nav_suggested ? SuggestedRecipesActivity.class
                    : SettingsActivity.class;
            Intent i = new Intent(a, target);
            i.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            a.startActivity(i);
            return true;
        });
    }
}
