package com.example.fruitretrofit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private TextView tvStatus;
    private FruitAdapter adapter;
    private List<Fruity> fruitList;
    private FruitDBHelper dbHelper;
    private ApiService apiService;

    public static final int EDIT_FRUIT_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        recyclerView = findViewById(R.id.recyclerFruits);
        tvStatus = findViewById(R.id.tvStatus);

        // Inicializar BD y API
        dbHelper = new FruitDBHelper(this);
        apiService = ApiClient.getRetrofit().create(ApiService.class);

        // Configurar RecyclerView
        fruitList = new ArrayList<>();
        adapter = new FruitAdapter(this, fruitList, new FruitAdapter.OnFruitClickListener() {
            @Override
            public void onEditClick(Fruity fruit) {
                Intent intent = new Intent(MainActivity.this, EditFruitActivity.class);
                intent.putExtra("fruit_id", fruit.getId());
                intent.putExtra("fruit_name", fruit.getName());
                intent.putExtra("fruit_family", fruit.getFamily());
                intent.putExtra("fruit_order", fruit.getOrder());
                intent.putExtra("fruit_genus", fruit.getGenus());

                if (fruit.getNutritions() != null) {
                    intent.putExtra("fruit_carbs", fruit.getNutritions().getCarbohydrates());
                    intent.putExtra("fruit_protein", fruit.getNutritions().getProtein());
                    intent.putExtra("fruit_fat", fruit.getNutritions().getFat());
                    intent.putExtra("fruit_calories", fruit.getNutritions().getCalories());
                    intent.putExtra("fruit_sugar", fruit.getNutritions().getSugar());
                }

                intent.putExtra("has_local_edit", fruit.hasLocalEdit());
                startActivity(intent);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Cargar datos
        loadFruits();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar al volver de edición
        loadFruits();
    }

    private void loadFruits() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            // Hay internet: cargar de API
            tvStatus.setText("🌐 Conectado - Cargando desde API...");
            loadFromApi();
        } else {
            // Sin internet: cargar de BD local
            tvStatus.setText("📴 Sin conexión - Mostrando datos locales");
            loadFromDatabase();
        }
    }

    private void loadFromApi() {
        apiService.getAllFruits().enqueue(new Callback<List<Fruity>>() {
            @Override
            public void onResponse(Call<List<Fruity>> call, Response<List<Fruity>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    fruitList.clear();
                    List<Fruity> apiFruits = response.body();

                    // Obtener IDs de frutas editadas localmente
                    List<Integer> editedIds = dbHelper.getEditedFruitIds();

                    for (Fruity fruit : apiFruits) {
                        // Marcar si tiene edición local
                        if (editedIds.contains(fruit.getId())) {
                            fruit.setHasLocalEdit(true);
                        }
                        fruitList.add(fruit);
                    }

                    adapter.notifyDataSetChanged();
                    tvStatus.setText("🌐 Conectado - " + fruitList.size() + " frutas cargadas");

                    Toast.makeText(MainActivity.this,
                            "Frutas cargadas desde API", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Fruity>> call, Throwable t) {
                tvStatus.setText("⚠️ Error de conexión - Mostrando datos locales");
                loadFromDatabase();
                Toast.makeText(MainActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFromDatabase() {
        fruitList.clear();
        List<Fruity> localFruits = dbHelper.getAllEditedFruits();

        if (localFruits.isEmpty()) {
            tvStatus.setText("📴 Sin conexión - No hay datos locales guardados");
            Toast.makeText(this, "No hay frutas guardadas localmente",
                    Toast.LENGTH_SHORT).show();
        } else {
            fruitList.addAll(localFruits);
            tvStatus.setText("📴 Sin conexión - " + localFruits.size() + " frutas locales");
        }

        adapter.notifyDataSetChanged();
    }
}