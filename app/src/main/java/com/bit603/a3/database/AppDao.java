package com.bit603.a3.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Data Access Object providing database operations for MenuItems and Orders.
 *
 * @author Matthew Oxley
 * @version 1.0
 */

@Dao
public interface AppDao {
    // MenuItem queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMenuItem(MenuItem... items);

    @Query("SELECT * FROM menu_items")
            LiveData<List<MenuItem>> getAllMenuItems();

    // Order queries
    @Insert
    void insertOrder(Order order);

    @Query("SELECT * FROM orders")
    LiveData<List<Order>> getAllOrders();
}
