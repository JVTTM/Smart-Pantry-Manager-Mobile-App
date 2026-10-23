package com.example.smartpantry;

import android.os.*;
import android.view.*;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_recipe_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        Recipe r = new DatabaseHelper(this).getRecipe(getIntent().getLongExtra("recipe_id", -1));
        if (r == null) {
            finish();
            return;
        }
        setTitle(r.name);

        StringBuilder sb = new StringBuilder();
        for (RecipeIngredient i : r.ingredients) {
            String q = i.quantity == Math.floor(i.quantity) ? String.valueOf((long) i.quantity) : String.valueOf(i.quantity);
            sb.append("\u2022 ").append(q).append(" ").append(i.unit).append("  ").append(i.name).append("\n");
        }
        ((TextView) findViewById(R.id.tvRecipeTitle)).setText(r.name);
        ((TextView) findViewById(R.id.tvIngredients)).setText(sb.toString().trim());
        ((TextView) findViewById(R.id.tvSteps)).setText(r.steps);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
