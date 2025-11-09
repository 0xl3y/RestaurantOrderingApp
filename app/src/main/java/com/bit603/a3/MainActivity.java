package com.bit603.a3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bit603.a3.youtube.YouTubeActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.bit603.a3.database.AppDatabase;

import java.util.List;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Main activity shown after login or guest selection.
 * Provides navigation to ordering, viewing orders, and YouTube activities.
 * Also handles sign-out for authenticated users.
 *
 * @author Matthew Oxley
 * @version 1.0
 */
public class MainActivity extends AppCompatActivity {

    private boolean isGuest = false;
    private GoogleSignInClient googleSignInClient;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase Auth and Google Sign-In client
        auth = FirebaseAuth.getInstance();

        // Configure Google Sign-In client
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Seed initial menu items into Room database (runs only once)
        new Thread(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            List<com.bit603.a3.database.MenuItem> items = db.appDao().getAllMenuItems().getValue();
            if (items == null || items.isEmpty()) {
                db.appDao().insertMenuItem(
                        new com.bit603.a3.database.MenuItem("001", "Cheeseburger", "Main", 8.50),
                        new com.bit603.a3.database.MenuItem("002", "Grilled Chicken", "Main", 9.00),
                        new com.bit603.a3.database.MenuItem("003", "Steak Sandwich", "Main", 10.50),
                        new com.bit603.a3.database.MenuItem("004", "Fries", "Side", 3.50),
                        new com.bit603.a3.database.MenuItem("005", "Garlic Bread", "Side", 4.00),
                        new com.bit603.a3.database.MenuItem("006", "Salad", "Side", 4.50),
                        new com.bit603.a3.database.MenuItem("007", "Cola", "Drink", 2.50),
                        new com.bit603.a3.database.MenuItem("008", "Orange Juice", "Drink", 3.00),
                        new com.bit603.a3.database.MenuItem("009", "Water", "Drink", 1.50)
                );
            }
        }).start();

        isGuest = getIntent().getBooleanExtra("isGuest", false);

        TextView statusText = findViewById(R.id.user_status);
        statusText.setText(isGuest ? "Guest User" : "Signed In");

        // Handle navigation and sign-out logic
        Button orderButton = findViewById(R.id.btn_order);
        Button viewOrdersButton = findViewById(R.id.btn_view_orders);
        Button youtubeButton = findViewById(R.id.btn_youtube);
        Button signOutButton = findViewById(R.id.btn_sign_out);

        orderButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OrderingActivity.class);
            intent.putExtra("isGuest", isGuest);
            startActivity(intent);
        });

        viewOrdersButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewOrdersActivity.class);
            intent.putExtra("isGuest", isGuest);
            startActivity(intent);
        });

        youtubeButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, YouTubeActivity.class);
            intent.putExtra("isGuest", isGuest);
            startActivity(intent);
        });

        // Sign-out logic for authenticated or guest users
        signOutButton.setOnClickListener(v -> {
            if (!isGuest) {
                auth.signOut();
                googleSignInClient.signOut().addOnCompleteListener(task -> {
                    Intent intent = new Intent(MainActivity.this, SignInActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });
            } else {
                // Guest mode just returns to SignInActivity
                Intent intent = new Intent(MainActivity.this, SignInActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}