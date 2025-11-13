package com.example.a1000apis;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/**
 * Clase que define la base de datos SQLite con Room.
 * Implementa el patrón Singleton para asegurar que solo haya una instancia.
 */
@Database(entities = {CatModel.class}, version = 1, exportSchema = false)
public abstract class CatDatabase extends RoomDatabase {

    // El DAO para acceder a las operaciones CRUD
    public abstract CatDao catDao();

    private static volatile CatDatabase INSTANCE;
    private static final String DATABASE_NAME = "cat_database";

    /**
     * Obtiene la instancia única de la base de datos (Singleton).
     */
    public static CatDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (CatDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            CatDatabase.class,
                            DATABASE_NAME
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}