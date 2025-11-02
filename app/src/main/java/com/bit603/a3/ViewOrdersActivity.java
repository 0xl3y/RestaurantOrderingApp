package com.bit603.a3;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bit603.a3.database.AppDatabase;
import com.bit603.a3.database.MenuItem;
import com.bit603.a3.database.Order;

import java.util.HashMap;
import java.util.Map;

/**
 * BIT603 Assessment 3
 *
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Displays all confirmed orders stored locally in Room database.
 *
 * @author Matthew Oxley
 * @version 1.0
 *
 */

public class ViewOrdersActivity extends AppCompatActivity {

    private AppDatabase db;
    private LinearLayout ordersContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_orders);

        db = AppDatabase.getDatabase(this);
        ordersContainer = findViewById(R.id.orders_container);

        db.appDao().getAllOrders().observe(this, orders -> {
            ordersContainer.removeAllViews();
            int orderNumber = 1;
            for (Order order : orders) {
                TextView orderHeader = new TextView(this);
                orderHeader.setText("Order #" + orderNumber++);
                orderHeader.setTextSize(18);
                ordersContainer.addView(orderHeader);

                String[] itemIds = order.menu_items.split(",");
                Map<String, Integer> counts = new HashMap<>();
                for (String id : itemIds) {
                    counts.put(id, counts.getOrDefault(id, 0) + 1);
                }

                db.appDao().getAllMenuItems().observe(this, menuItems -> {
                    for (MenuItem item : menuItems) {
                        if (counts.containsKey(item.id)) {
                            TextView orderItem = new TextView(this);
                            orderItem.setText("• " + item.name + " x" + counts.get(item.id));
                            ordersContainer.addView(orderItem);
                        }
                    }
                });
            }
        });
    }
}