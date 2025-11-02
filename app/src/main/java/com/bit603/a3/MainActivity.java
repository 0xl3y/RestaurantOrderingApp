package com.bit603.a3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Main activity shown after login or guest selection.
 * Provides navigation to ordering, viewing orders, and YouTube activities.
 *
 *  * @author Matthew Oxley
 *  * @version 1.0
 *
 */

public class MainActivity extends AppCompatActivity {

    private boolean isGuest = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if launched as guest
        isGuest = getIntent().getBooleanExtra("isGuest", false);

        TextView statusText = findViewById(R.id.user_status);
        statusText.setText(isGuest ? "Guest User" : "Signed In");

        Button orderButton = findViewById(R.id.btn_order);
        Button viewOrdersButton = findViewById(R.id.btn_view_orders);
        Button youtubeButton = findViewById(R.id.btn_youtube);

        orderButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OrderingActivity.class);
            intent.putExtra("isGuest", isGuest);
            startActivity(intent);
        });

        viewOrdersButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewOrdersActivity.class);
            startActivity(intent);
        });

        youtubeButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, YouTubeActivity.class);
            startActivity(intent);
        });
    }
}