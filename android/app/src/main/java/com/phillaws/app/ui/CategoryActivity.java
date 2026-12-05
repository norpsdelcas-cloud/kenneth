package com.phillaws.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.phillaws.app.R;
import com.phillaws.app.data.LawRepository;
import com.phillaws.app.model.Law;
import com.phillaws.app.ui.adapter.LawAdapter;

import java.util.List;

public class CategoryActivity extends SessionActivity {

    public static final String EXTRA_CATEGORY_ID = "category_id";
    public static final String EXTRA_CATEGORY_NAME = "category_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        setContentView(R.layout.activity_category);

        long categoryId = getIntent().getLongExtra(EXTRA_CATEGORY_ID, -1L);
        String categoryName = getIntent().getStringExtra(EXTRA_CATEGORY_NAME);

        TextView title = findViewById(R.id.tvCategoryTitle);
        title.setText(categoryName == null ? getString(R.string.law_categories) : categoryName);

        List<Law> categoryLaws = new LawRepository(this).getLawsByCategory(categoryId);
        ((TextView) findViewById(R.id.tvLawCount))
                .setText(getString(R.string.law_count, categoryLaws.size()));

        RecyclerView list = findViewById(R.id.rvLaws);
        LawAdapter adapter = new LawAdapter(law -> {
            Intent intent = new Intent(this, LawDetailActivity.class);
            intent.putExtra(LawDetailActivity.EXTRA_LAW_ID, law.id);
            startActivity(intent);
        });
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        adapter.submit(categoryLaws);

        boolean empty = categoryLaws.isEmpty();
        findViewById(R.id.tvEmpty).setVisibility(empty ? View.VISIBLE : View.GONE);
        list.setVisibility(empty ? View.GONE : View.VISIBLE);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
