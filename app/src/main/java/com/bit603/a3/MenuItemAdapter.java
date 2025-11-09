package com.bit603.a3;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bit603.a3.database.MenuItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BIT603 Assessment 3
 *
 * Adapter for displaying menu items with quantity controls.
 *
 * Provides:
 * - getItems() to expose current menu list
 * - getSelectedQuantities() to expose current selections
 * - reliable callback to update totals
 *
 * @author Matthew Oxley
 * @version 1.0
 */

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder> {

    private final List<MenuItem> menuItems;
    private final Map<String, Integer> selectedQuantities;
    private final OnQuantityChangeListener listener;

    public interface OnQuantityChangeListener {
        void onQuantityChanged();
    }

    public MenuItemAdapter(List<MenuItem> items, OnQuantityChangeListener listener) {
        this.menuItems = items;
        this.selectedQuantities = new HashMap<>();
        this.listener = listener;
        // initialize quantities to 0 (helps avoid null checks later)
        if (items != null) {
            for (MenuItem it : items) {
                selectedQuantities.put(it.id, 0);
            }
        }
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.menu_item_row, parent, false);
        return new MenuItemViewHolder(view);
    }

    // Binds each menu item to a row in the RecyclerView and updates quantities
    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        MenuItem item = menuItems.get(position);

        holder.name.setText(item.name);
        holder.cost.setText(String.format("$%.2f", item.cost));

        // Ensure quantity text is always in sync with map
        int quantity = selectedQuantities.getOrDefault(item.id, 0);
        holder.quantity.setText(String.valueOf(quantity));

        holder.plusButton.setOnClickListener(v -> {
            int current = selectedQuantities.getOrDefault(item.id, 0);
            if (current < 4) {
                int updated = current + 1;
                selectedQuantities.put(item.id, updated);
                holder.quantity.setText(String.valueOf(updated));
                Log.d("MenuAdapter", "Increased " + item.id + " to " + updated);
                if (listener != null) listener.onQuantityChanged();
            }
        });

        holder.minusButton.setOnClickListener(v -> {
            int current = selectedQuantities.getOrDefault(item.id, 0);
            if (current > 0) {
                int updated = current - 1;
                selectedQuantities.put(item.id, updated);
                holder.quantity.setText(String.valueOf(updated));
                Log.d("MenuAdapter", "Decreased " + item.id + " to " + updated);
                if (listener != null) listener.onQuantityChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return (menuItems == null) ? 0 : menuItems.size();
    }

    /**
     * Returns a copy of the selected quantities map to avoid accidental modification.
     */
    public Map<String, Integer> getSelectedQuantities() {
        return new HashMap<>(selectedQuantities);
    }

    /**
     * Expose the underlying menu items list so callers can iterate and access item metadata.
     */
    public List<MenuItem> getItems() {
        return menuItems;
    }

    static class MenuItemViewHolder extends RecyclerView.ViewHolder {
        TextView name, cost, quantity;
        Button plusButton, minusButton;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.menu_name);
            cost = itemView.findViewById(R.id.menu_cost);
            quantity = itemView.findViewById(R.id.menu_quantity);
            plusButton = itemView.findViewById(R.id.plus_button);
            minusButton = itemView.findViewById(R.id.minus_button);
        }
    }
}