package com.example.fruitretrofit;

public class Nutrition {
    private double carbohydrates;
    private double protein;
    private double fat;
    private int calories;
    private double sugar;

    public Nutrition() {}

    public Nutrition(double carbohydrates, double protein, double fat, int calories, double sugar) {
        this.carbohydrates = carbohydrates;
        this.protein = protein;
        this.fat = fat;
        this.calories = calories;
        this.sugar = sugar;
    }

    public double getCarbohydrates() {
        return carbohydrates;
    }

    public double getProtein() {
        return protein;
    }

    public double getFat() {
        return fat;
    }

    public int getCalories() {
        return calories;
    }

    public double getSugar() {
        return sugar;
    }

    public void setCarbohydrates(double carbohydrates) {
        this.carbohydrates = carbohydrates;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public void setFat(double fat) {
        this.fat = fat;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public void setSugar(double sugar) {
        this.sugar = sugar;
    }
}
