package com.example.fruitretrofit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

public class EditFruitActivity extends AppCompatActivity {
    private TextView tvEmoji;
    private TextInputEditText etName;
    private TextInputEditText etFamily, etOrder, etGenus;
    private TextInputEditText etCarbs, etProtein, etFat, etCalories, etSugar;
    private Button btnSave, btnDelete;

    private FruitDBHelper dbHelper;
    private int fruitId;
    private boolean hasLocalEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_fruit);

        // Inicializar DBHelper
        dbHelper = new FruitDBHelper(this);

        // Inicializar vistas
        initViews();

        // Obtener datos del intent
        loadFruitData();

        // Configurar botones
        setupButtons();
    }

    private void initViews() {
        tvEmoji = findViewById(R.id.tvFruitEmoji);
        etName = findViewById(R.id.etName);

        etFamily = findViewById(R.id.etFamily);
        etOrder = findViewById(R.id.etOrder);
        etGenus = findViewById(R.id.etGenus);

        etCarbs = findViewById(R.id.etCarbs);
        etProtein = findViewById(R.id.etProtein);
        etFat = findViewById(R.id.etFat);
        etCalories = findViewById(R.id.etCalories);
        etSugar = findViewById(R.id.etSugar);

        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
    }

    private void loadFruitData() {
        fruitId = getIntent().getIntExtra("fruit_id", -1);
        hasLocalEdit = getIntent().getBooleanExtra("has_local_edit", false);
        tvEmoji.setText(FruitAdapter.getFruitEmoji(fruitId));
        // Si tiene edición local, cargar desde BD
        if (hasLocalEdit) {
            Fruity localFruit = dbHelper.getEditedFruitById(fruitId);
            if (localFruit != null) {
                loadFruitToForm(localFruit);
                btnDelete.setEnabled(true);
                return;
            }
        }

        // Cargar desde intent (datos de API)
        etName.setText(getIntent().getStringExtra("fruit_name"));
        etFamily.setText(getIntent().getStringExtra("fruit_family"));
        etOrder.setText(getIntent().getStringExtra("fruit_order"));
        etGenus.setText(getIntent().getStringExtra("fruit_genus"));

        etCarbs.setText(String.valueOf(getIntent().getDoubleExtra("fruit_carbs", 0)));
        etProtein.setText(String.valueOf(getIntent().getDoubleExtra("fruit_protein", 0)));
        etFat.setText(String.valueOf(getIntent().getDoubleExtra("fruit_fat", 0)));
        etCalories.setText(String.valueOf(getIntent().getIntExtra("fruit_calories", 0)));
        etSugar.setText(String.valueOf(getIntent().getDoubleExtra("fruit_sugar", 0)));

        btnDelete.setEnabled(hasLocalEdit);
    }

    private void loadFruitToForm(Fruity fruit) {
        etName.setText(fruit.getName());
        etFamily.setText(fruit.getFamily());
        etOrder.setText(fruit.getOrder());
        etGenus.setText(fruit.getGenus());

        if (fruit.getNutritions() != null) {
            etCarbs.setText(String.valueOf(fruit.getNutritions().getCarbohydrates()));
            etProtein.setText(String.valueOf(fruit.getNutritions().getProtein()));
            etFat.setText(String.valueOf(fruit.getNutritions().getFat()));
            etCalories.setText(String.valueOf(fruit.getNutritions().getCalories()));
            etSugar.setText(String.valueOf(fruit.getNutritions().getSugar()));
        }
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveFruit());

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("🗑️ Eliminar edición")
                    .setMessage("¿Deseas eliminar la edición local de esta fruta?")
                    .setPositiveButton("Eliminar", (dialog, which) -> deleteFruit())
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void saveFruit() {
        // Validar campos
        if (!validateFields()) {
            Toast.makeText(this, "Por favor completa todos los campos",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear objeto Fruity
        Fruity fruit = new Fruity();
        fruit.setId(fruitId);
        fruit.setName(etName.getText().toString().trim());
        fruit.setFamily(etFamily.getText().toString().trim());
        fruit.setOrder(etOrder.getText().toString().trim());
        fruit.setGenus(etGenus.getText().toString().trim());

        // Crear objeto Nutrition
        Nutrition nutrition = new Nutrition();
        nutrition.setCarbohydrates(parseDouble(etCarbs.getText().toString()));
        nutrition.setProtein(parseDouble(etProtein.getText().toString()));
        nutrition.setFat(parseDouble(etFat.getText().toString()));
        nutrition.setCalories(parseInt(etCalories.getText().toString()));
        nutrition.setSugar(parseDouble(etSugar.getText().toString()));

        fruit.setNutritions(nutrition);

        // Guardar en BD
        long result = dbHelper.insertOrUpdateFruit(fruit);

        if (result > 0) {
            Toast.makeText(this, "✅ Fruta guardada correctamente",
                    Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "❌ Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteFruit() {
        int result = dbHelper.deleteFruit(fruitId);

        if (result > 0) {
            Toast.makeText(this, "🗑️ Edición eliminada", Toast.LENGTH_SHORT).show();
            setResult(RESULT_OK);
            finish();
        } else {
            Toast.makeText(this, "❌ Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateFields() {
        return !isEmpty(etName) && !isEmpty(etFamily) && !isEmpty(etOrder) &&
                !isEmpty(etGenus) && !isEmpty(etCarbs) && !isEmpty(etProtein) &&
                !isEmpty(etFat) && !isEmpty(etCalories) && !isEmpty(etSugar);
    }

    private boolean isEmpty(TextInputEditText editText) {
        return editText.getText() == null ||
                editText.getText().toString().trim().isEmpty();
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}