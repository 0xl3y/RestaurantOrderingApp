package com.bit603.a3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bit603.a3.database.AppDatabase;
import com.bit603.a3.database.MenuItem;
import com.bit603.a3.database.Order;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * ViewOrders activity - displays a list of all orders stored in the local database.
 * Includes a back button to return to the main menu.
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public class ViewOrdersActivity extends AppCompatActivity {

    private AppDatabase db;
    private LinearLayout ordersContainer;
    private Button backButton;
    private boolean isGuest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_orders);

        ordersContainer = findViewById(R.id.orders_container);
        backButton = findViewById(R.id.btn_back_main);
        db = AppDatabase.getDatabase(this);

        isGuest = getIntent().getBooleanExtra("isGuest", false);

        // Back button
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ViewOrdersActivity.this, MainActivity.class);
            intent.putExtra("isGuest", isGuest);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Observe both orders and menu items to keep UI updated
        db.appDao().getAllOrders().observe(this, orders -> {
            db.appDao().getAllMenuItems().observe(this, menuItems -> {
                displayOrders(orders, menuItems);
            });
        });
    }

    // Render orders dynamically into LinearLayout
    private void displayOrders(List<Order> orders, List<MenuItem> menuItems) {
        ordersContainer.removeAllViews();

        if (orders == null || orders.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No orders found.");
            emptyText.setPadding(0, 20, 0, 0);
            ordersContainer.addView(emptyText);
            return;
        }

        int orderNumber = 1;

        for (Order order : orders) {
            TextView header = new TextView(this);
            header.setText("Order #" + orderNumber++);
            header.setTextSize(18);
            header.setPadding(0, 16, 0, 8);
            ordersContainer.addView(header);

            Map<String, Integer> counts = new HashMap<>();
            for (String id : order.menu_items.split(",")) {
                counts.put(id, counts.getOrDefault(id, 0) + 1);
            }

            for (MenuItem item : menuItems) {
                if (counts.containsKey(item.id)) {
                    TextView orderItem = new TextView(this);
                    orderItem.setText("• " + item.name + " x" + counts.get(item.id));
                    orderItem.setTextSize(16);
                    orderItem.setPadding(16, 4, 0, 4);
                    ordersContainer.addView(orderItem);
                }
            }
        }
    }
}