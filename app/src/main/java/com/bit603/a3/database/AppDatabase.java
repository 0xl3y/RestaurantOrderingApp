package com.bit603.a3.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * BIT603 Assessment 3
 * Name: Matthew Oxley
 * ID: 4334720
 * Created: 29th October 2025
 *
 * Abstract Room Database class managing access to the DAO and entities.
 *
 * @author Matthew Oxley
 * @version 1.0
 */

@Database(entities = {MenuItem.class, Order.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    // Expose DAO to the rest of the app
    public abstract AppDao appDao();


    // Singleton instance (ensures only one DB object exists)
    private static volatile AppDatabase INSTANCE;


    /**
     * Returns the singleton instance of the Room database.
     * Uses double-checked locking for thread safety.
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    // Create and initialize database
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "restaurant_db")
                            .fallbackToDestructiveMigration()   // Resets DB if schema changes
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}