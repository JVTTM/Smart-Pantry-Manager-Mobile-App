package com.example.smartpantry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.*;

public class AddEditItemActivity extends AppCompatActivity {
    private static final String[] UNITS = {"g", "kg", "ml", "l", "tsp", "tbsp", "cup", "pcs"};
    private DatabaseHelper db;
    private EditText etName, etQty, etExpiry;
    private Spinner spUnit;
    private long itemId = -1;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_add_edit);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        db = new DatabaseHelper(this);

        etName = findViewById(R.id.etName);
        etQty = findViewById(R.id.etQty);
        etExpiry = findViewById(R.id.etExpiry);
        spUnit = findViewById(R.id.spUnit);
        spUnit.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, UNITS));

        etExpiry.setFocusable(false);
        etExpiry.setOnClickListener(v -> pickDate());
        etExpiry.setOnLongClickListener(v -> { etExpiry.setText(""); return true; });

        itemId = getIntent().getLongExtra("item_id", -1);
        if (itemId != -1) {
            setTitle("Edit Ingredient");
            PantryItem p = db.getPantryItem(itemId);
            if (p != null) {
                etName.setText(p.name);
                etQty.setText(p.quantity == Math.floor(p.quantity) ? String.valueOf((long) p.quantity) : String.valueOf(p.quantity));
                for (int i = 0; i < UNITS.length; i++) if (UNITS[i].equals(p.unit)) spUnit.setSelection(i);
                etExpiry.setText(p.expiry == null ? "" : p.expiry);
            }
        } else {
            setTitle("Add Ingredient");
        }
        ((Button) findViewById(R.id.btnSave)).setOnClickListener(v -> save());
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                etExpiry.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String qtyStr = etQty.getText().toString().trim();
        etName.setError(null); etQty.setError(null);

        if (name.isEmpty()) {
            etName.setError("Ingredient name is required");
            return;
        }
        if (qtyStr.isEmpty()) {
            etQty.setError("Quantity is required");
            return;
        }
        double qty;
        try { qty = Double.parseDouble(qtyStr); }
        catch (NumberFormatException e) { etQty.setError("Enter a valid number"); return; }

        if (qty <= 0) {
            etQty.setError("Quantity must be greater than 0");
            return;
        }

        PantryItem p = new PantryItem(itemId, name, qty, (String) spUnit.getSelectedItem(), etExpiry.getText().toString().trim());
        if (itemId == -1) {
            db.insertPantry(p);
        }
        else {
            db.updatePantry(p);
        }
        Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}
