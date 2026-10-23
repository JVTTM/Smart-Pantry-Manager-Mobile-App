package com.example.smartpantry;

import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import androidx.appcompat.app.*;
import androidx.recyclerview.widget.*;
import com.google.android.material.floatingactionbutton.FloatingActionButton;



public class PantryListActivity extends AppCompatActivity {
    private DatabaseHelper db;
    private PantryAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_pantry);
        setTitle("My Pantry");
        db = new DatabaseHelper(this);

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvPantry);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PantryAdapter(new PantryAdapter.Listener() {
            @Override public void onEdit(PantryItem item) {
                Intent i = new Intent(PantryListActivity.this, AddEditItemActivity.class);
                i.putExtra("item_id", item.id);
                startActivity(i);
            }
            @Override public void onDelete(PantryItem item) {
                new AlertDialog.Builder(PantryListActivity.this)
                        .setTitle("Delete ingredient?")
                        .setMessage("Remove " + item.name + " from your pantry?")
                        .setPositiveButton("Delete", (d, w) -> { db.deletePantry(item.id); refresh(); })
                        .setNegativeButton("Cancel", null).show();
            }
        });
        rv.setAdapter(adapter);

        ((FloatingActionButton) findViewById(R.id.fabAdd)).setOnClickListener(v ->
                startActivity(new Intent(this, AddEditItemActivity.class)));
        NavHelper.setup(this, R.id.nav_pantry);
    }

    @Override protected void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        List<PantryItem> items = db.getAllPantry();
        boolean alerts = getSharedPreferences("settings", MODE_PRIVATE).getBoolean("expiry_alerts", true);
        adapter.setItems(items, alerts);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
