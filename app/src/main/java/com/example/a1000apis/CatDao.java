package com.example.a1000apis;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * Interfaz de Acceso a Datos (DAO) para las operaciones CRUD en la tabla 'saved_cats'.
 */
@Dao
public interface CatDao {

    // CREATE: Insertar un nuevo gato. Si el ID ya existe, lo reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCat(CatModel cat);

    // READ: Obtener todos los gatos guardados. LiveData permite la actualización en tiempo real.
    @Query("SELECT * FROM saved_cats ORDER BY apiId DESC")
    LiveData<List<CatModel>> getAllCats();

    // UPDATE: Actualizar la descripción u otros campos de un gato existente.
    @Update
    void updateCat(CatModel cat);

    // DELETE: Eliminar un gato de la base de datos.
    @Delete
    void deleteCat(CatModel cat);
}