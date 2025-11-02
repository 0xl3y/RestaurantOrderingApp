package com.bit603.a3;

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
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Adapter for displaying menu items with quantity controls.
 *
 * @author Matthew Oxley
 * @version 1.0
 *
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
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.menu_item_row, parent, false);
        return new MenuItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        MenuItem item = menuItems.get(position);

        holder.name.setText(item.name);
        holder.cost.setText(String.format("$%.2f", item.cost));

        int quantity = selectedQuantities.getOrDefault(item.id, 0);
        holder.quantity.setText(String.valueOf(quantity));

        holder.plusButton.setOnClickListener(v -> {
            int current = selectedQuantities.getOrDefault(item.id, 0);
            if (current < 4) {
                selectedQuantities.put(item.id, current + 1);
                holder.quantity.setText(String.valueOf(current + 1));
                listener.onQuantityChanged();
            }
        });

        holder.minusButton.setOnClickListener(v -> {
            int current = selectedQuantities.getOrDefault(item.id, 0);
            if (current > 0) {
                selectedQuantities.put(item.id, current - 1);
                holder.quantity.setText(String.valueOf(current - 1));
                listener.onQuantityChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public Map<String, Integer> getSelectedQuantities() {
        return selectedQuantities;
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