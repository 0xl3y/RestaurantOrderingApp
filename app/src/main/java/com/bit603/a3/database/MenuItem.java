package com.bit603.a3.database;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Represents a menu item in the restaurant ordering app database.
 * Each item has a manually assigned ID, name, category, and cost.
 *
 * @author Matthew Oxley
 * @version 1.0
 */

@Entity(tableName = "menu_items")
public class MenuItem {
    @PrimaryKey
    @NonNull
    public String id;   // Unique string identifier for menu item

    public String name;     // Item name (e.g., "Cheeseburger")
    public String category; // Category (e.g., "Main", "Side", "Drink")
    public double cost;     // Price of item

    /**
     * Constructor used by Room to create MenuItem entities.
     */
    public MenuItem(@NonNull String id, String name, String category, double cost) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.cost = cost;
    }
}