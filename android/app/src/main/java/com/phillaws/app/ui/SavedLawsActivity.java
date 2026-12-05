package com.phillaws.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.phillaws.app.R;
import com.phillaws.app.data.BookmarkRepository;
import com.phillaws.app.model.Law;
import com.phillaws.app.ui.adapter.LawAdapter;

import java.util.List;

public class SavedLawsActivity extends SessionActivity {

    private BookmarkRepository bookmarks;
    private LawAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        setContentView(R.layout.activity_saved_laws);
        bookmarks = new BookmarkRepository(this);

        RecyclerView list = findViewById(R.id.rvSaved);
        adapter = new LawAdapter(law -> {
            Intent intent = new Intent(this, LawDetailActivity.class);
            intent.putExtra(LawDetailActivity.EXTRA_LAW_ID, law.id);
            startActivity(intent);
        });
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        setupBottomNav();
        highlightSavedTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Skipped when onCreate is already sending an unauthenticated user to login.
        if (bookmarks != null) {
            loadSavedLaws();
        }
    }

    private void loadSavedLaws() {
        List<Law> saved = bookmarks.getSavedLaws(session.getUserId());
        adapter.submit(saved);

        boolean empty = saved.isEmpty();
        findViewById(R.id.tvEmpty).setVisibility(empty ? View.VISIBLE : View.GONE);
        findViewById(R.id.rvSaved).setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void setupBottomNav() {
        findViewById(R.id.navHome).setOnClickListener(v -> openDashboard());
        findViewById(R.id.navSearch).setOnClickListener(v -> openDashboard());
        findViewById(R.id.navAbout).setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.about_title)
                        .setMessage(R.string.about_body)
                        .setPositiveButton(R.string.ok, null)
                        .show());
    }

    private void openDashboard() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void highlightSavedTab() {
        int gold = ContextCompat.getColor(this, R.color.gold);
        int muted = ContextCompat.getColor(this, R.color.text_secondary);

        ((TextView) findViewById(R.id.icSaved)).setTextColor(gold);
        ((TextView) findViewById(R.id.lblSaved)).setTextColor(gold);
        ((TextView) findViewById(R.id.icHome)).setTextColor(muted);
        ((TextView) findViewById(R.id.lblHome)).setTextColor(muted);
    }
}
