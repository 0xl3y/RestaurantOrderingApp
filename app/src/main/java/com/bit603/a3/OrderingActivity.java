package com.bit603.a3;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.RecyclerView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bit603.a3.database.AppDatabase;
import com.bit603.a3.database.MenuItem;
import com.bit603.a3.database.Order;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * BIT603 Assessment 3
 *
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Activity for creating and confirming orders.
 * Saves locally and uploads to Firebase Firestore.
 *
 * @author Matthew Oxley
 * @version 1.0
 *
 */

public class OrderingActivity extends AppCompatActivity {

    private AppDatabase db;
    private FirebaseFirestore firestore;
    private TextView totalText;
    private Button confirmButton;
    private boolean isGuest;
    private MenuItemAdapter adapter;
    private CollectionReference ordersCollection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ordering);

        db = AppDatabase.getDatabase(this);
        firestore = FirebaseFirestore.getInstance();
        ordersCollection = firestore.collection("orders");

        totalText = findViewById(R.id.total_cost);
        confirmButton = findViewById(R.id.confirm_button);
        isGuest = getIntent().getBooleanExtra("isGuest", false);
        confirmButton.setEnabled(!isGuest);

        RecyclerView recyclerView = findViewById(R.id.menu_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        db.appDao().getAllMenuItems().observe(this, items -> {
            adapter = new MenuItemAdapter(items, this::updateTotal);
            recyclerView.setAdapter(adapter);

            confirmButton.setOnClickListener(v -> {
                Map<String, Integer> quantities = adapter.getSelectedQuantities();
                if (quantities.isEmpty()) {
                    Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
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
                new Thread(() -> db.appDao().insertOrder(newOrder)).start();

                Map<String, Object> cloudOrder = new HashMap<>();
                cloudOrder.put("menu_items", newOrder.menu_items);
                cloudOrder.put("timestamp", new Date());

                ordersCollection.add(cloudOrder)
                        .addOnSuccessListener(docRef ->
                                Toast.makeText(this, "Order uploaded to cloud", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());

                finish();
            });
        });

        listenForCloudUpdates();
    }

    private void updateTotal() {
        db.appDao().getAllMenuItems().observe(this, items -> {
            double total = 0.0;
            if (adapter != null) {
                for (MenuItem item : items) {
                    int qty = adapter.getSelectedQuantities().getOrDefault(item.id, 0);
                    total += item.cost * qty;
                }
            }
            totalText.setText(String.format("Total: $%.2f", total));
        });
    }

    private void listenForCloudUpdates() {
        ordersCollection.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.e("Firestore", "Listen failed", error);
                return;
            }
            if (value != null) {
                Log.d("Firestore", "Cloud data changed: " + value.size() + " orders");
                for (QueryDocumentSnapshot doc : value) {
                    Log.d("Firestore", "Order: " + doc.getString("menu_items"));
                }
            }
        });
    }
}