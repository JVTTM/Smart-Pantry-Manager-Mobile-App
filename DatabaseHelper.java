package com.example.smartpantry;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "pantry.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context c) { super(c, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE pantry (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, quantity REAL NOT NULL, unit TEXT NOT NULL, expiry TEXT)");
        db.execSQL("CREATE TABLE recipes (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, steps TEXT NOT NULL)");
        db.execSQL("CREATE TABLE recipe_ingredients (id INTEGER PRIMARY KEY AUTOINCREMENT, recipe_id INTEGER NOT NULL, name TEXT NOT NULL, quantity REAL NOT NULL, unit TEXT NOT NULL, FOREIGN KEY(recipe_id) REFERENCES recipes(id))");
        seedRecipes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS recipe_ingredients");
        db.execSQL("DROP TABLE IF EXISTS recipes");
        db.execSQL("DROP TABLE IF EXISTS pantry");
        onCreate(db);
    }

    public long insertPantry(PantryItem p) {
        return getWritableDatabase().insert("pantry", null, toValues(p));
    }
    public int updatePantry(PantryItem p) {
        return getWritableDatabase().update("pantry", toValues(p), "id=?", new String[]{String.valueOf(p.id)});
    }
    public int deletePantry(long id) {
        return getWritableDatabase().delete("pantry", "id=?", new String[]{String.valueOf(id)});
    }
    public PantryItem getPantryItem(long id) {
        Cursor c = getReadableDatabase().query("pantry", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        try { return c.moveToFirst() ? fromCursor(c) : null; } finally { c.close(); }
    }

    public List<PantryItem> getAllPantry() {
        List<PantryItem> list = new ArrayList<>();
        Cursor c = getReadableDatabase().query("pantry", null, null, null, null, null, "name COLLATE NOCASE");
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    private ContentValues toValues(PantryItem p) {
        ContentValues v = new ContentValues();
        v.put("name", p.name); v.put("quantity", p.quantity); v.put("unit", p.unit); v.put("expiry", p.expiry);
        return v;
    }

    private PantryItem fromCursor(Cursor c) {
        return new PantryItem(c.getLong(0), c.getString(1), c.getDouble(2), c.getString(3), c.getString(4));
    }

    public List<Recipe> getAllRecipes() {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("recipes", null, null, null, null, null, "name");
        while (c.moveToNext()) {
            Recipe r = new Recipe(c.getLong(0), c.getString(1), c.getString(2));
            loadIngredients(db, r);
            list.add(r);
        }
        c.close();
        return list;
    }

    public Recipe getRecipe(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query("recipes", null, "id=?", new String[]{String.valueOf(id)}, null, null, null);
        try {
            if (!c.moveToFirst()) return null;
            Recipe r = new Recipe(c.getLong(0), c.getString(1), c.getString(2));
            loadIngredients(db, r);
            return r;
        } finally { c.close(); }
    }

    private void loadIngredients(SQLiteDatabase db, Recipe r) {
        Cursor c = db.query("recipe_ingredients", null, "recipe_id=?", new String[]{String.valueOf(r.id)}, null, null, "id");
        while (c.moveToNext()) r.ingredients.add(new RecipeIngredient(c.getString(2), c.getDouble(3), c.getString(4)));
        c.close();
    }

    private void seed(SQLiteDatabase db, String name, String steps, String... ings) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("steps", steps);
        long rid = db.insert("recipes", null, v);
        for (String s : ings) {
            String[] p = s.split("\\|");
            ContentValues iv = new ContentValues();
            iv.put("recipe_id", rid); iv.put("name", p[0]);
            iv.put("quantity", Double.parseDouble(p[1])); iv.put("unit", p[2]);
            db.insert("recipe_ingredients", null, iv);
        }
    }

    private void seedRecipes(SQLiteDatabase db) {
        seed(db, "Scrambled Eggs", "1. Beat the eggs with salt.\n2. Melt butter in a pan on low heat.\n3. Pour in eggs and stir gently until just set.", "egg|3|pcs", "butter|10|g", "salt|1|tsp");
        seed(db, "Pancakes", "1. Whisk flour, sugar, milk and eggs into a batter.\n2. Pour small rounds into a hot greased pan.\n3. Flip when bubbles form.", "flour|200|g", "milk|300|ml", "egg|2|pcs", "sugar|2|tbsp");
        seed(db, "Egg Fried Rice", "1. Cook and cool the rice.\n2. Fry chopped onion in oil.\n3. Add rice and soy sauce, push aside, scramble eggs in the pan.\n4. Mix everything together.", "rice|200|g", "egg|2|pcs", "onion|1|pcs", "soy sauce|2|tbsp", "oil|1|tbsp");
        seed(db, "Mashed Potatoes", "1. Peel and boil potatoes until soft.\n2. Drain and mash with butter and warm milk.\n3. Season with salt.", "potato|500|g", "butter|30|g", "milk|100|ml", "salt|1|tsp");
        seed(db, "Beef Burgers", "1. Season the minced beef and shape into patties.\n2. Fry until browned and cooked through.\n3. Place patties in burger buns.\n4. Add lettuce, tomato and sauce.", "minced beef|250|g", "burger buns|2|pcs", "lettuce|2|leaves", "tomato|1|pcs", "tomato sauce|2|tbsp");        seed(db, "Vegetable Soup", "1. Chop carrots, potatoes and onion.\n2. Simmer in stock for 25 minutes.\n3. Season and serve.", "carrot|2|pcs", "potato|2|pcs", "onion|1|pcs", "vegetable stock|500|ml");
        seed(db, "Cheese Toast", "1. Butter the outside of the bread.\n2. Place cheese between slices.\n3. Toast in a pan until golden on both sides.", "bread|2|pcs", "cheese|40|g", "butter|10|g");
        seed(db, "Oatmeal", "1. Combine oats and milk in a pot.\n2. Simmer, stirring, for 5 minutes.\n3. Drizzle with honey.", "oats|80|g", "milk|250|ml", "honey|1|tbsp");
        seed(db, "Guacamole", "1. Mash the avocados.\n2. Stir in lime juice, diced tomato and salt.\n3. Serve with chips or toast.", "avocado|2|pcs", "lime|1|pcs", "tomato|1|pcs", "salt|0.5|tsp");
        seed(db, "Greek Salad", "1. Chop cucumber, tomatoes and onion.\n2. Add crumbled feta.\n3. Dress with olive oil.", "cucumber|1|pcs", "tomato|3|pcs", "feta cheese|100|g", "olive oil|2|tbsp", "onion|1|pcs");
        seed(db, "French Toast", "1. Whisk eggs, milk and sugar.\n2. Dip bread slices.\n3. Fry until golden on both sides.", "bread|4|pcs", "egg|2|pcs", "milk|100|ml", "sugar|1|tbsp");
        seed(db, "Fruit Salad", "1. Wash and prepare the fruit.\n2. Cut fruit into bite-sized pieces.\n3. Mix together in a bowl and serve.", "apple|1|pcs", "banana|1|pcs", "orange|1|pcs", "grapes|100|g");
        seed(db, "French Fries", "1. Peel the potatoes and cut into strips.\n2. Rinse and dry thoroughly.\n3. Toss with oil and salt.\n4. Bake at 220°C until crispy, turning halfway.", "potato|3|pcs", "oil|2|tbsp", "salt|1|pinch");
        seed(db, "Chicken Drumsticks", "1. Mix oil, paprika and garlic.\n2. Coat the drumsticks with the seasoning.\n3. Place on a baking tray.\n4. Bake at 200°C until cooked through and browned.", "chicken drumsticks|6|pcs", "olive oil|2|tbsp", "paprika|1|tsp", "garlic|2|cloves", "salt|1|pinch");
        seed(db, "Baked Salmon", "1. Place salmon fillets in a baking dish.\n2. Drizzle with olive oil and lemon juice.\n3. Season with salt and black pepper.\n4. Bake at 200°C until the fish flakes easily.", "salmon fillet|2|pcs", "olive oil|1|tbsp", "lemon|1/2|pcs", "black pepper|1|pinch", "salt|1|pinch");
        seed(db, "Koeksisters", "1. Mix flour, baking powder, butter and water to make a dough.\n2. Knead lightly and let the dough rest.\n3. Shape into plaits and fry until golden.\n4. Dip the hot koeksisters into cold sugar syrup.\n5. Allow excess syrup to drain before serving.", "flour|250|g", "baking powder|2|tsp", "butter|30|g", "water|120|ml", "sugar|200|g", "oil|500|ml");
    }
}
