package com.example.resep_app;

public class Recipe {
    private String id;
    private String title;
    private String ingredients;
    private String steps;
    private String userId;

    public Recipe() {
        // Firebase
    }

    public Recipe(String id, String title, String ingredients, String steps, String userId) {
        this.id = id;
        this.title = title;
        this.ingredients = ingredients;
        this.steps = steps;
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getSteps() {
        return steps;
    }

    public String getUserId() {
        return userId;
    }
}
