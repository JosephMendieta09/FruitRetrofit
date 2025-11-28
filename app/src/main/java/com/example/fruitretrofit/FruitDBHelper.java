package com.example.fruitretrofit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class FruitDBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fruits.db";
    private static final int DATABASE_VERSION = 1;

    // Tabla de frutas modificadas
    private static final String TABLE_FRUITS = "edited_fruits";
    private static final String COL_ID = "id";
    private static final String COL_NAME = "name";
    private static final String COL_FAMILY = "family";
    private static final String COL_ORDER = "fruit_order";
    private static final String COL_GENUS = "genus";
    private static final String COL_CARBS = "carbohydrates";
    private static final String COL_PROTEIN = "protein";
    private static final String COL_FAT = "fat";
    private static final String COL_CALORIES = "calories";
    private static final String COL_SUGAR = "sugar";

    public FruitDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_FRUITS + " (" +
                COL_ID + " INTEGER PRIMARY KEY, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_FAMILY + " TEXT, " +
                COL_ORDER + " TEXT, " +
                COL_GENUS + " TEXT, " +
                COL_CARBS + " REAL, " +
                COL_PROTEIN + " REAL, " +
                COL_FAT + " REAL, " +
                COL_CALORIES + " INTEGER, " +
                COL_SUGAR + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FRUITS);
        onCreate(db);
    }

    // Insertar o actualizar fruta editada
    public long insertOrUpdateFruit(Fruity fruit) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_ID, fruit.getId());
        values.put(COL_NAME, fruit.getName());
        values.put(COL_FAMILY, fruit.getFamily());
        values.put(COL_ORDER, fruit.getOrder());
        values.put(COL_GENUS, fruit.getGenus());

        if (fruit.getNutritions() != null) {
            values.put(COL_CARBS, fruit.getNutritions().getCarbohydrates());
            values.put(COL_PROTEIN, fruit.getNutritions().getProtein());
            values.put(COL_FAT, fruit.getNutritions().getFat());
            values.put(COL_CALORIES, fruit.getNutritions().getCalories());
            values.put(COL_SUGAR, fruit.getNutritions().getSugar());
        }

        // Intentar actualizar primero
        int rows = db.update(TABLE_FRUITS, values, COL_ID + "=?",
                new String[]{String.valueOf(fruit.getId())});

        if (rows == 0) {
            // Si no existe, insertar
            return db.insert(TABLE_FRUITS, null, values);
        }
        return rows;
    }

    // Obtener todas las frutas editadas
    public List<Fruity> getAllEditedFruits() {
        List<Fruity> fruits = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FRUITS, null);

        if (cursor.moveToFirst()) {
            do {
                Fruity fruit = new Fruity();
                fruit.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                fruit.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
                fruit.setFamily(cursor.getString(cursor.getColumnIndexOrThrow(COL_FAMILY)));
                fruit.setOrder(cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER)));
                fruit.setGenus(cursor.getString(cursor.getColumnIndexOrThrow(COL_GENUS)));

                Nutrition nutrition = new Nutrition();
                nutrition.setCarbohydrates(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CARBS)));
                nutrition.setProtein(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROTEIN)));
                nutrition.setFat(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FAT)));
                nutrition.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CALORIES)));
                nutrition.setSugar(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUGAR)));

                fruit.setNutritions(nutrition);
                fruit.setHasLocalEdit(true);
                fruits.add(fruit);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return fruits;
    }

    // Obtener fruta editada por ID
    public Fruity getEditedFruitById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FRUITS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);

        Fruity fruit = null;
        if (cursor.moveToFirst()) {
            fruit = new Fruity();
            fruit.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
            fruit.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)));
            fruit.setFamily(cursor.getString(cursor.getColumnIndexOrThrow(COL_FAMILY)));
            fruit.setOrder(cursor.getString(cursor.getColumnIndexOrThrow(COL_ORDER)));
            fruit.setGenus(cursor.getString(cursor.getColumnIndexOrThrow(COL_GENUS)));

            Nutrition nutrition = new Nutrition();
            nutrition.setCarbohydrates(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_CARBS)));
            nutrition.setProtein(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PROTEIN)));
            nutrition.setFat(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_FAT)));
            nutrition.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CALORIES)));
            nutrition.setSugar(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUGAR)));

            fruit.setNutritions(nutrition);
            fruit.setHasLocalEdit(true);
        }
        cursor.close();
        return fruit;
    }

    // Verificar si una fruta tiene edición local
    public boolean hasLocalEdit(int fruitId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FRUITS, new String[]{COL_ID},
                COL_ID + "=?", new String[]{String.valueOf(fruitId)},
                null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Eliminar fruta editada
    public int deleteFruit(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_FRUITS, COL_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    // Obtener IDs de frutas editadas (para marcar en la lista)
    public List<Integer> getEditedFruitIds() {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FRUITS, new String[]{COL_ID},
                null, null, null, null, null);

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return ids;
    }
}

