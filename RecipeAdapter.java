package com.example.smartpantry;

import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.VH> {
    public interface Listener { void onClick(Recipe r); }

    private List<Recipe> items = new ArrayList<>();
    private final Listener listener;

    public RecipeAdapter(Listener l) {
        this.listener = l;
    }

    public void setItems(List<Recipe> list) {
        this.items = list;
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_recipe, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Recipe r = items.get(pos);
        h.name.setText(r.name);
        h.count.setText(r.ingredients.size() + " ingredients - you have them all");
        h.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, count;
        VH(View v) {
            super(v);
            name = v.findViewById(R.id.tvRecipeName);
            count = v.findViewById(R.id.tvRecipeCount);
        }
    }
}
