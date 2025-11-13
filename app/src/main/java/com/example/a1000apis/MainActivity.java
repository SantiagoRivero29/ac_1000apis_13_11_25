package com.example.a1000apis;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String CAT_API_BASE_URL = "https://api.thecatapi.com/v1/";

    // Vistas de la UI
    private ImageView imageViewCat;
    private TextView textViewStatus;
    private Button buttonNewCat;
    private Button buttonSaveCat;
    private EditText editTextDescription;
    private ListView listViewSavedCats;

    // Componentes de la API
    private CatApiService catApiService;
    private CatModel currentCat; // El gato actualmente visible

    // Componentes de la Base de Datos (SQLite/Room)
    private CatDao catDao;
    // Manejador de hilos para operaciones de BD (Room requiere NO estar en el Main Thread)
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    // Adaptador para la lista de gatos guardados
    private List<CatModel> savedCatsList = new ArrayList<>();
    private ArrayAdapter<CatModel> arrayAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- 1. Inicialización de Vistas ---
        imageViewCat = findViewById(R.id.imageViewCat);
        textViewStatus = findViewById(R.id.textViewStatus);
        buttonNewCat = findViewById(R.id.buttonNewCat);
        buttonSaveCat = findViewById(R.id.buttonSaveCat);
        editTextDescription = findViewById(R.id.editTextDescription);
        listViewSavedCats = findViewById(R.id.listViewSavedCats);

        // --- 2. Inicialización de Retrofit (API) ---
        initializeRetrofit();

        // --- 3. Inicialización de Room (SQLite) ---
        initializeRoom();

        // --- 4. Configuración de Listeners ---
        buttonNewCat.setOnClickListener(v -> fetchCatImage());
        buttonSaveCat.setOnClickListener(v -> saveCat());

        // Listener para los elementos de la lista: CRUD (Editar/Eliminar)
        listViewSavedCats.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                CatModel selectedCat = savedCatsList.get(position);
                showCrudDialog(selectedCat);
            }
        });

        // Cargar el primer gato al iniciar
        fetchCatImage();
    }

    /**
     * Inicializa la instancia de Retrofit y el servicio de la API.
     */
    private void initializeRetrofit() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(CAT_API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        catApiService = retrofit.create(CatApiService.class);
    }

    /**
     * Inicializa la base de datos Room y obtiene el DAO.
     */
    private void initializeRoom() {
        CatDatabase db = CatDatabase.getDatabase(this);
        catDao = db.catDao();

        // Inicializar adaptador de la ListView
        arrayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                savedCatsList
        );
        listViewSavedCats.setAdapter(arrayAdapter);

        // Observar la lista de gatos en tiempo real con LiveData
        loadSavedCats();
    }

    /**
     * Realiza la petición a la API para obtener una imagen de gato al azar.
     */
    private void fetchCatImage() {
        textViewStatus.setText("Cargando nuevo gato... ¡miau!");
        buttonNewCat.setEnabled(false);
        buttonSaveCat.setEnabled(false);
        editTextDescription.setText(""); // Limpiar descripción

        Call<List<CatModel>> call = catApiService.getCatImage(1);

        call.enqueue(new Callback<List<CatModel>>() {
            @Override
            public void onResponse(Call<List<CatModel>> call, Response<List<CatModel>> response) {
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    currentCat = response.body().get(0);
                    loadCatImage(currentCat.getUrl());
                    textViewStatus.setText("Nuevo gato ID: " + currentCat.getApiId());
                } else {
                    textViewStatus.setText("Error al obtener la imagen de la API.");
                    Log.e(TAG, "Respuesta no exitosa o vacía: " + response.code());
                }
                buttonNewCat.setEnabled(true);
                buttonSaveCat.setEnabled(true);
            }

            @Override
            public void onFailure(Call<List<CatModel>> call, Throwable t) {
                textViewStatus.setText("Error de conexión. Revisa tu red.");
                Log.e(TAG, "Fallo en la petición de Retrofit: " + t.getMessage());
                buttonNewCat.setEnabled(true);
                buttonSaveCat.setEnabled(false);
            }
        });
    }

    /**
     * Carga la imagen usando Glide y maneja el estado del UI.
     */
    private void loadCatImage(String url) {
        Glide.with(this)
                .load(url)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_background)
                .into(imageViewCat);
    }

    /**
     * C: CREATE - Guarda el gato actual en la base de datos SQLite con la descripción dada.
     */
    private void saveCat() {
        if (currentCat == null) {
            Toast.makeText(this, "Primero carga un gato nuevo.", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = editTextDescription.getText().toString().trim();
        if (description.isEmpty()) {
            Toast.makeText(this, "Por favor, añade una descripción antes de guardar.", Toast.LENGTH_LONG).show();
            return;
        }

        CatModel catToSave = new CatModel(currentCat.getApiId(), currentCat.getUrl(), description);

        executorService.execute(() -> {
            catDao.insertCat(catToSave);
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "¡Gato guardado exitosamente!", Toast.LENGTH_SHORT).show();
                editTextDescription.setText("");
            });
        });
    }

    /**
     * R: READ - Observa los cambios en la base de datos y actualiza la ListView.
     */
    private void loadSavedCats() {
        catDao.getAllCats().observe(this, cats -> {
            savedCatsList.clear();
            savedCatsList.addAll(cats);
            arrayAdapter.notifyDataSetChanged();
            textViewStatus.setText(savedCatsList.size() + " gatos guardados. ID del gato actual: " + (currentCat != null ? currentCat.getApiId() : "N/A"));
        });
    }

    /**
     * Muestra un diálogo para EDITAR o ELIMINAR un gato de la lista.
     */
    private void showCrudDialog(CatModel cat) {
        final EditText input = new EditText(this);
        input.setText(cat.getDescription());

        loadCatImage(cat.getUrl());

        new AlertDialog.Builder(this)
                .setTitle("Gestión del Gato: " + cat.getApiId())
                .setMessage("Edita la descripción o elimina el gato.")
                .setView(input)
                .setPositiveButton("Actualizar", (dialog, which) -> {
                    String newDescription = input.getText().toString().trim();
                    if (!newDescription.isEmpty()) {
                        cat.setDescription(newDescription);
                        updateCat(cat);
                    } else {
                        Toast.makeText(this, "La descripción no puede estar vacía.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Eliminar", (dialog, which) -> deleteCat(cat))
                .setNeutralButton("Cancelar", (dialog, which) -> {
                    if(currentCat != null) loadCatImage(currentCat.getUrl());
                    dialog.cancel();
                })
                .show();
    }

    /**
     * U: UPDATE - Actualiza la descripción de un gato existente.
     */
    private void updateCat(CatModel cat) {
        executorService.execute(() -> {
            catDao.updateCat(cat);
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Descripción actualizada.", Toast.LENGTH_SHORT).show());
        });
    }

    /**
     * D: DELETE - Elimina un gato de la base de datos.
     */
    private void deleteCat(CatModel cat) {
        executorService.execute(() -> {
            catDao.deleteCat(cat);
            runOnUiThread(() -> Toast.makeText(MainActivity.this, "Gato eliminado de la lista.", Toast.LENGTH_SHORT).show());
        });
    }
}