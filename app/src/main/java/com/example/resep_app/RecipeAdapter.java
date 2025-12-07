package com.example.resep_app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipeList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Recipe recipe);
        void onEditClick(Recipe recipe);
        void onDeleteClick(Recipe recipe);
    }

    public RecipeAdapter(List<Recipe> recipeList, OnItemClickListener listener) {
        this.recipeList = recipeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);
        holder.bind(recipe, listener);
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvIngredients, tvSteps;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvIngredients = itemView.findViewById(R.id.tvIngredients);
            tvSteps = itemView.findViewById(R.id.tvSteps);
        }

        public void bind(final Recipe recipe, final OnItemClickListener listener) {
            tvTitle.setText(recipe.getTitle());
            tvIngredients.setText(recipe.getIngredients());
            tvSteps.setText(recipe.getSteps());

            itemView.setOnClickListener(v -> listener.onItemClick(recipe));

            itemView.findViewById(R.id.btnEdit).setOnClickListener(v ->
                    listener.onEditClick(recipe));

            itemView.findViewById(R.id.btnDelete).setOnClickListener(v ->
                    listener.onDeleteClick(recipe));
        }
    }

    public void updateList(List<Recipe> newList) {
        recipeList = newList;
        notifyDataSetChanged();
    }
}