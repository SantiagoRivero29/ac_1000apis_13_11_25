package com.example.a1000apis;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

/**
 * Interfaz que define las llamadas a la API de TheCatAPI.
 * Retrofit implementará automáticamente los métodos definidos aquí.
 */
public interface CatApiService {

    // Define la petición GET al endpoint de búsqueda de imágenes
    // El endpoint es: /v1/images/search
    // El parámetro "limit" se añade como un Query
    @GET("images/search")
    Call<List<CatModel>> getCatImage(@Query("limit") int limit);
}