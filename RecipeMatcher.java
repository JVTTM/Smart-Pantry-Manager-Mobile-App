package com.example.smartpantry;

import java.util.*;

public class RecipeMatcher {

    public static String normalizeName(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        if (s.length() > 3) {
            if (s.endsWith("ies")) s = s.substring(0, s.length() - 3) + "y";
            else if (s.endsWith("oes")) s = s.substring(0, s.length() - 2);
            else if (s.endsWith("ss") || s.endsWith("us")) {}
            else if (s.endsWith("s")) s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static String key(String name, String unit) {
        return normalizeName(name) + "|" + UnitUtil.family(unit);
    }

    private static Map<String, Double> buildStock(List<PantryItem> pantry) {
        Map<String, Double> stock = new HashMap<>();
        for (PantryItem p : pantry) {
            String k = key(p.name, p.unit);
            Double cur = stock.get(k);
            stock.put(k, (cur == null ? 0 : cur) + UnitUtil.toBase(p.quantity, p.unit));
        }
        return stock;
    }

    public static int countMissing(Recipe r, Map<String, Double> stock) {
        int missing = 0;
        for (RecipeIngredient ing : r.ingredients) {
            Double have = stock.get(key(ing.name, ing.unit));
            if (have == null || have + 1e-9 < UnitUtil.toBase(ing.quantity, ing.unit)) missing++;
        }
        return missing;
    }

    public static List<Recipe> findStrictMatches(List<Recipe> recipes, List<PantryItem> pantry) {
        Map<String, Double> stock = buildStock(pantry);
        List<Recipe> out = new ArrayList<>();
        for (Recipe r : recipes) {
            if (!r.ingredients.isEmpty() && countMissing(r, stock) == 0) {
                out.add(r);
            }
        }
        return out;
    }
}
