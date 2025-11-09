package com.bit603.a3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bit603.a3.database.AppDatabase;
import com.bit603.a3.database.MenuItem;
import com.bit603.a3.database.Order;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Ordering activity - allows users to view menu items, select quantities,
 * calculate total cost, and place orders (if signed in).
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public class OrderingActivity extends AppCompatActivity {

    private AppDatabase db;
    private RecyclerView recyclerView;
    private TextView totalText;
    private Button confirmButton, backButton;
    private MenuItemAdapter adapter;
    private boolean isGuest;
    private CollectionReference ordersCollection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ordering);

        db = AppDatabase.getDatabase(this);
        ordersCollection = FirebaseFirestore.getInstance().collection("orders");

        recyclerView = findViewById(R.id.menu_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        totalText = findViewById(R.id.total_cost);
        confirmButton = findViewById(R.id.confirm_button);
        backButton = findViewById(R.id.btn_back_main);

        isGuest = getIntent().getBooleanExtra("isGuest", false);
        confirmButton.setEnabled(!isGuest);

        // If user already signed in, skip login screen
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(OrderingActivity.this, MainActivity.class);
            intent.putExtra("isGuest", isGuest);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Observe menu items from local Room database
        db.appDao().getAllMenuItems().observe(this, items -> {
            if (items == null || items.isEmpty()) {
                Toast.makeText(this, "No menu items found", Toast.LENGTH_SHORT).show();
                return;
            }

            adapter = new MenuItemAdapter(items, this::updateTotal);
            recyclerView.setAdapter(adapter);

            // Only attach listener once adapter is ready
            confirmButton.setOnClickListener(v -> {
                if (adapter == null || adapter.getSelectedQuantities().isEmpty()) {
                    Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                } else {
                    placeOrder();
                }
            });

            // initial total update in case selectedQuantities were pre-filled
            updateTotal();
        });
    }

    // Dynamically calculate and display order total
    private void updateTotal() {
        double total = 0;

        // defensive checks
        if (adapter == null) {
            totalText.setText("Total: $0.00");
            return;
        }

        Map<String, Integer> quantities = adapter.getSelectedQuantities();
        List<MenuItem> items = adapter.getItems(); // <-- CORRECT method name

        if (items == null || items.isEmpty()) {
            totalText.setText("Total: $0.00");
            return;
        }

        for (MenuItem item : items) {
            int quantity = quantities.getOrDefault(item.id, 0);
            total += item.cost * quantity;
        }

        totalText.setText("Total: $" + String.format("%.2f", total));
    }

    // Save order locally and upload to Firestore
    private void placeOrder() {
        if (adapter == null) {
            Toast.makeText(this, "Adapter not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Integer> quantities = adapter.getSelectedQuantities();
        if (quantities.isEmpty()) {
            Toast.makeText(this, "Select items before placing order", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder orderIds = new StringBuilder();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                orderIds.append(entry.getKey()).append(",");
            }
        }

        if (orderIds.length() > 0) orderIds.deleteCharAt(orderIds.length() - 1);

        Order newOrder = new Order(orderIds.toString());

        // Save locally
        new Thread(() -> db.appDao().insertOrder(newOrder)).start();

        // Upload to Firestore
        Map<String, Object> cloudOrder = new HashMap<>();
        cloudOrder.put("menu_items", newOrder.menu_items);
        cloudOrder.put("timestamp", System.currentTimeMillis());

        ordersCollection.add(cloudOrder)
                .addOnSuccessListener(docRef -> Toast.makeText(this, "Order placed!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());

        finish();
    }
}