package com.example.resep_app;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddEditRecipeActivity extends AppCompatActivity {

    private EditText etTitle, etIngredients, etSteps;
    private Button btnSave;
    private ImageButton btnBack;
    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;
    private String recipeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_recipe);

        mAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("recipes");

        etTitle = findViewById(R.id.etTitle);
        etIngredients = findViewById(R.id.etIngredients);
        etSteps = findViewById(R.id.etSteps);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Cek edit atau tambah baru
        if (getIntent().hasExtra("recipe_id")) {
            recipeId = getIntent().getStringExtra("recipe_id");
            etTitle.setText(getIntent().getStringExtra("recipe_title"));
            etIngredients.setText(getIntent().getStringExtra("recipe_ingredients"));
            etSteps.setText(getIntent().getStringExtra("recipe_steps"));
            setTitle("Edit Resep");
        } else {
            recipeId = null;
            setTitle("Tambah Resep Baru");
        }

        btnSave.setOnClickListener(v -> saveRecipe());
    }

    private void saveRecipe() {
        String title = etTitle.getText().toString().trim();
        String ingredients = etIngredients.getText().toString().trim();
        String steps = etSteps.getText().toString().trim();

        if (title.isEmpty()) {
            etTitle.setError("Judul harus diisi");
            etTitle.requestFocus();
            return;
        }

        if (ingredients.isEmpty()) {
            etIngredients.setError("Bahan-bahan harus diisi");
            etIngredients.requestFocus();
            return;
        }

        if (steps.isEmpty()) {
            etSteps.setError("Langkah-langkah harus diisi");
            etSteps.requestFocus();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        Recipe recipe = new Recipe(recipeId, title, ingredients, steps, userId);

        if (recipeId == null) {
            // Tambah baru
            String id = databaseReference.push().getKey();
            if (id != null) {
                recipe.setId(id);
                databaseReference.child(id).setValue(recipe)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(this, "Resep berhasil disimpan", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(this, "Gagal menyimpan resep", Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        } else {
            // Update
            databaseReference.child(recipeId).setValue(recipe)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Resep berhasil diupdate", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Gagal mengupdate resep", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}