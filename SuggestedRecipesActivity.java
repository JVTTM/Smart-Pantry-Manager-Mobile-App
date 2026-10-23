package com.example.smartpantry;

import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import java.util.*;

public class SuggestedRecipesActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private RecipeAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_suggested);
        setTitle("Suggested Recipes");
        db = new DatabaseHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvRecipes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(r -> {
            Intent i = new Intent(this, RecipeDetailActivity.class);
            i.putExtra("recipe_id", r.id);
            startActivity(i);
        });
        rv.setAdapter(adapter);
        NavHelper.setup(this, R.id.nav_suggested);
    }

    @Override
    protected void onResume() {
        super.onResume();
        List<Recipe> matches = RecipeMatcher.findStrictMatches(db.getAllRecipes(), db.getAllPantry());
        adapter.setItems(matches);
        tvEmpty.setVisibility(matches.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
