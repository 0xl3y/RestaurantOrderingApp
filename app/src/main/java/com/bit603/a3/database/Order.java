package com.bit603.a3.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Represents a customer order containing a list of menu item IDs.
 * Menu item IDs are stored as a comma-separated string.
 *
 * @author Matthew Oxley
 * @version 1.0
 */

@Entity (tableName = "orders")
public class Order {
    @PrimaryKey(autoGenerate = true)
    public int id;  // Auto-generated order ID (local only)

    public String menu_items;   // Comma-separated string of menu item IDs

    /**
     * Creates an Order object with a given list of menu item IDs.
     */
    public Order(String menu_items) {
        this.menu_items = menu_items;
    }
}