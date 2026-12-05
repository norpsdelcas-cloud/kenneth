package com.phillaws.app.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.phillaws.app.R;
import com.phillaws.app.data.LawRepository;
import com.phillaws.app.model.Category;
import com.phillaws.app.model.Law;
import com.phillaws.app.ui.adapter.CategoryAdapter;
import com.phillaws.app.ui.adapter.LawAdapter;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class DashboardActivity extends SessionActivity {

    private LawRepository laws;

    private CategoryAdapter categoryAdapter;
    private LawAdapter featuredAdapter;
    private LawAdapter resultsAdapter;

    private EditText searchField;
    private View resultsGroup;
    private TextView resultsCount;
    private TextView resultsEmpty;
    private RecyclerView resultsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        setContentView(R.layout.activity_dashboard);
        laws = new LawRepository(this);

        searchField = findViewById(R.id.etSearch);
        resultsGroup = findViewById(R.id.groupSearchResults);
        resultsCount = findViewById(R.id.tvResultsCount);
        resultsEmpty = findViewById(R.id.tvResultsEmpty);
        resultsList = findViewById(R.id.rvResults);

        RecyclerView categoryGrid = findViewById(R.id.rvCategories);
        categoryAdapter = new CategoryAdapter(this::openCategory);
        categoryGrid.setLayoutManager(new GridLayoutManager(this, 2));
        categoryGrid.setAdapter(categoryAdapter);
        categoryGrid.setNestedScrollingEnabled(false);

        RecyclerView featuredList = findViewById(R.id.rvFeatured);
        featuredAdapter = new LawAdapter(
                law -> openLaw(law.id), R.string.featured_label, R.string.explore_law);
        featuredList.setLayoutManager(new LinearLayoutManager(this));
        featuredList.setAdapter(featuredAdapter);
        featuredList.setNestedScrollingEnabled(false);

        resultsAdapter = new LawAdapter(law -> openLaw(law.id));
        resultsList.setLayoutManager(new LinearLayoutManager(this));
        resultsList.setAdapter(resultsAdapter);
        resultsList.setNestedScrollingEnabled(false);

        List<Category> categories = laws.getCategories();
        categoryAdapter.submit(categories);
        ((TextView) findViewById(R.id.tvCategoryCount))
                .setText(getString(R.string.category_count_format, categories.size()));
        featuredAdapter.submit(laws.getFeaturedLaws());

        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                applySearch(s.toString());
            }
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
        setupHeroCard();
        setupBottomNav();
    }

    /**
     * The artwork on the dashboard card can be a still or an animated GIF: ImageDecoder hands
     * back an {@link Animatable} for animations, which is played straight away.
     */
    private void setupHeroCard() {
        View card = findViewById(R.id.heroCard);
        ImageView art = findViewById(R.id.ivHeroArt);

        try {
            ImageDecoder.Source source =
                    ImageDecoder.createSource(getResources(), R.drawable.dashboard_hero);
            Drawable artwork = ImageDecoder.decodeDrawable(source);
            art.setImageDrawable(artwork);
            if (artwork instanceof Animatable) {
                ((Animatable) artwork).start();
            }
        } catch (IOException e) {
            art.setImageResource(R.drawable.dashboard_hero);
        }

        card.setOnClickListener(v -> focusSearch());
        card.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
                    break;
                default:
                    break;
            }
            return false;
        });

        card.setAlpha(0f);
        card.setTranslationY(24f);
        card.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void focusSearch() {
        searchField.requestFocus();
        InputMethodManager keyboard =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (keyboard != null) {
            keyboard.showSoftInput(searchField, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void applySearch(String rawQuery) {
        String query = rawQuery.trim().toLowerCase(Locale.US);
        categoryAdapter.filter(query);

        if (query.isEmpty()) {
            resultsGroup.setVisibility(View.GONE);
            return;
        }

        List<Law> matches = laws.searchLaws(query);
        resultsAdapter.submit(matches);
        resultsCount.setText(getString(R.string.search_results_count, matches.size()));

        boolean empty = matches.isEmpty();
        resultsEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        resultsList.setVisibility(empty ? View.GONE : View.VISIBLE);
        resultsGroup.setVisibility(View.VISIBLE);
    }

    private void setupBottomNav() {
        ScrollView content = findViewById(R.id.scrollContent);

        findViewById(R.id.navHome).setOnClickListener(v -> content.smoothScrollTo(0, 0));

        findViewById(R.id.navSearch).setOnClickListener(v -> focusSearch());

        findViewById(R.id.navSaved).setOnClickListener(v ->
                startActivity(new Intent(this, SavedLawsActivity.class)));

        findViewById(R.id.navAbout).setOnClickListener(v -> showAboutDialog());
    }

    private void openCategory(Category category) {
        Intent intent = new Intent(this, CategoryActivity.class);
        intent.putExtra(CategoryActivity.EXTRA_CATEGORY_ID, category.id);
        intent.putExtra(CategoryActivity.EXTRA_CATEGORY_NAME, category.name);
        startActivity(intent);
    }

    private void openLaw(long lawId) {
        Intent intent = new Intent(this, LawDetailActivity.class);
        intent.putExtra(LawDetailActivity.EXTRA_LAW_ID, lawId);
        startActivity(intent);
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.logout)
                .setMessage(R.string.logout_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.logout, (dialog, which) -> {
                    session.clear();
                    goToLogin();
                })
                .show();
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(R.string.about_body)
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
