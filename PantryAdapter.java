package com.example.smartpantry;

import android.graphics.Color;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.*;


public class PantryAdapter extends RecyclerView.Adapter<PantryAdapter.VH> {
    public interface Listener { void onEdit(PantryItem item); void onDelete(PantryItem item); }

    private List<PantryItem> items = new ArrayList<>();
    private final Listener listener;
    private boolean expiryAlerts = true;

    public PantryAdapter(Listener l) { this.listener = l; }

    public void setItems(List<PantryItem> list, boolean expiryAlerts) {
        this.items = list; this.expiryAlerts = expiryAlerts; notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_pantry, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        PantryItem it = items.get(pos);
        String q = it.quantity == Math.floor(it.quantity) ? String.valueOf((long) it.quantity) : String.valueOf(it.quantity);
        h.name.setText(it.name);
        String sub = q + " " + it.unit;
        int color = Color.DKGRAY;
        if (it.expiry != null && !it.expiry.isEmpty()) {
            sub += "  |  Expires " + it.expiry;
            if (expiryAlerts && daysUntil(it.expiry) <= 3) {
                sub += daysUntil(it.expiry) < 0 ? "  (EXPIRED)" : "  (expiring soon!)";
                color = Color.RED;
            }
        }
        h.detail.setText(sub);
        h.detail.setTextColor(color);
        h.itemView.setOnClickListener(v -> listener.onEdit(it));
        h.delete.setOnClickListener(v -> listener.onDelete(it));
    }

    @Override public int getItemCount() { return items.size(); }

    private long daysUntil(String yyyyMMdd) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(yyyyMMdd);
            return (d.getTime() - System.currentTimeMillis()) / 86400000L;
        } catch (Exception e) { return Long.MAX_VALUE; }
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, detail; ImageButton delete;
        VH(View v) {
            super(v);
            name = v.findViewById(R.id.tvName); detail = v.findViewById(R.id.tvDetail); delete = v.findViewById(R.id.btnDelete);
        }
    }
}
