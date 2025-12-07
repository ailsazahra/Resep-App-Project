package com.example.resep_app;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout llRecipesContainer;
    private List<Recipe> recipeList;
    private DatabaseReference databaseReference;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            redirectToLogin();
            return;
        }

        ImageButton btnMenu = findViewById(R.id.btnMenu);
        btnMenu.setOnClickListener(v -> showMenuPopup(v));

        databaseReference = FirebaseDatabase.getInstance().getReference("recipes");

        llRecipesContainer = findViewById(R.id.llRecipesContainer);

        recipeList = new ArrayList<>();

        ImageButton fabAddRecipe = findViewById(R.id.fabAddRecipe);
        fabAddRecipe.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, AddEditRecipeActivity.class));
        });

        loadRecipes();
    }

    private void openEditRecipeActivity(Recipe recipe) {
        Intent intent = new Intent(MainActivity.this, AddEditRecipeActivity.class);
        intent.putExtra("recipe_id", recipe.getId());
        intent.putExtra("recipe_title", recipe.getTitle());
        intent.putExtra("recipe_ingredients", recipe.getIngredients());
        intent.putExtra("recipe_steps", recipe.getSteps());
        startActivity(intent);
    }

    private void deleteRecipe(Recipe recipe) {
        databaseReference.child(recipe.getId()).removeValue();
    }

    private void showMenuPopup(View anchorView) {
        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        MenuInflater inflater = popupMenu.getMenuInflater();
        inflater.inflate(R.menu.main_menu, popupMenu.getMenu());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            popupMenu.setForceShowIcon(true);
            popupMenu.setGravity(Gravity.END);
        } else {
            try {
                Field[] fields = popupMenu.getClass().getDeclaredFields();
                for (Field field : fields) {
                    if ("mPopup".equals(field.getName())) {
                        field.setAccessible(true);
                        Object menuPopupHelper = field.get(popupMenu);
                        Class<?> classPopupHelper = Class.forName(menuPopupHelper.getClass().getName());
                        Method setForceIcons = classPopupHelper.getMethod("setForceShowIcon", boolean.class);
                        setForceIcons.invoke(menuPopupHelper, true);
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (id == R.id.menu_logout) {
                logout();
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void addRecipeCardToLayout(final Recipe recipe) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View recipeView = inflater.inflate(R.layout.item_recipe, llRecipesContainer, false);

        TextView tvTitle = recipeView.findViewById(R.id.tvTitle);
        TextView tvIngredients = recipeView.findViewById(R.id.tvIngredients);
        TextView tvSteps = recipeView.findViewById(R.id.tvSteps);
        Button btnEdit = recipeView.findViewById(R.id.btnEdit);
        Button btnDelete = recipeView.findViewById(R.id.btnDelete);

        tvTitle.setText(recipe.getTitle());
        tvIngredients.setText(recipe.getIngredients());
        tvSteps.setText(recipe.getSteps());

        recipeView.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            intent.putExtra("title", recipe.getTitle());
            intent.putExtra("ingredients", recipe.getIngredients());
            intent.putExtra("steps", recipe.getSteps());
            startActivity(intent);
        });

        btnEdit.setOnClickListener(v -> openEditRecipeActivity(recipe));

        btnDelete.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Hapus Resep")
                    .setMessage("Apakah Anda yakin ingin menghapus resep ini?")
                    .setPositiveButton("Ya", (dialog, which) -> deleteRecipe(recipe))
                    .setNegativeButton("Tidak", null)
                    .show();
        });

        llRecipesContainer.addView(recipeView);
    }

    private void loadRecipes() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            redirectToLogin();
            return;
        }

        String userId = user.getUid();
        databaseReference.orderByChild("userId").equalTo(userId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        llRecipesContainer.removeAllViews();
                        recipeList.clear();

                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            Recipe recipe = snapshot.getValue(Recipe.class);
                            if (recipe != null) {
                                recipe.setId(snapshot.getKey());
                                recipeList.add(recipe);

                                addRecipeCardToLayout(recipe);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        // Baris 208 (atau di sekitar sini)
                        // PASTIKAN BARIS INI TIDAK MEMILIKI STRING YANG TERPUTUS:
                        Toast.makeText(MainActivity.this,
                                "Gagal memuat data: " + databaseError.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void redirectToLogin() {
        Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void logout() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Apakah Anda yakin ingin logout?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    mAuth.signOut();
                    redirectToLogin();
                })
                .setNegativeButton("Tidak", null)
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mAuth.getCurrentUser() == null) {
            redirectToLogin();
        }
    }
}