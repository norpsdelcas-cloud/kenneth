package com.phillaws.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.phillaws.app.R;
import com.phillaws.app.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Two-column category grid that can be filtered by the dashboard search field.
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryClick {
        void onCategory(Category category);
    }

    private final List<Category> allCategories = new ArrayList<>();
    private final List<Category> visibleCategories = new ArrayList<>();
    private final OnCategoryClick listener;

    public CategoryAdapter(OnCategoryClick listener) {
        this.listener = listener;
    }

    public void submit(List<Category> categories) {
        allCategories.clear();
        allCategories.addAll(categories);
        visibleCategories.clear();
        visibleCategories.addAll(categories);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        visibleCategories.clear();

        if (query == null || query.isEmpty()) {
            visibleCategories.addAll(allCategories);
        } else {
            String needle = query.toLowerCase(Locale.US);
            for (Category category : allCategories) {
                boolean matches = category.name.toLowerCase(Locale.US).contains(needle)
                        || category.description.toLowerCase(Locale.US).contains(needle);
                if (matches) {
                    visibleCategories.add(category);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = visibleCategories.get(position);
        holder.icon.setText(category.icon);
        holder.name.setText(category.name);
        holder.description.setText(category.description);
        holder.itemView.setOnClickListener(v -> listener.onCategory(category));
    }

    @Override
    public int getItemCount() {
        return visibleCategories.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        final TextView icon;
        final TextView name;
        final TextView description;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.tvIcon);
            name = itemView.findViewById(R.id.tvName);
            description = itemView.findViewById(R.id.tvDescription);
        }
    }
}
