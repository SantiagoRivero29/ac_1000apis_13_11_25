package com.example.a1000apis;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

/**
 * Entidad de Room para la tabla 'saved_cats' y POJO para Retrofit.
 */
@Entity(tableName = "saved_cats")
public class CatModel {

    // Clave primaria de la tabla Room. Usamos el ID de la API.
    @PrimaryKey(autoGenerate = false)
    @SerializedName("id")
    private String apiId;

    @ColumnInfo(name = "url")
    @SerializedName("url")
    private String url;

    // Campo que guardará la descripción que el usuario ingrese
    @ColumnInfo(name = "description")
    private String description;

    // Constructor para Retrofit (petición de la API)
    public CatModel(String apiId, String url) {
        this.apiId = apiId;
        this.url = url;
    }

    // Constructor para Room (lectura y escritura de la base de datos)
    public CatModel(String apiId, String url, String description) {
        this.apiId = apiId;
        this.url = url;
        this.description = description;
    }

    // --- Getters y Setters ---

    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description != null ? description : "";
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Método para mostrar en la ListView
    @Override
    public String toString() {
        return "ID: " + apiId + " | Descripción: " + getDescription();
    }
}