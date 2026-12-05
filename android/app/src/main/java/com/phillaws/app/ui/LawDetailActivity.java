package com.phillaws.app.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.phillaws.app.R;
import com.phillaws.app.data.BookmarkRepository;
import com.phillaws.app.data.LawRepository;
import com.phillaws.app.model.Law;

import java.util.List;

public class LawDetailActivity extends SessionActivity {

    public static final String EXTRA_LAW_ID = "law_id";

    private final int[] emptyWhenMissing = {
            R.id.sectionExplanation,
            R.id.sectionDates,
            R.id.sectionProvisions,
            R.id.sectionPenalties,
            R.id.sectionReference
    };

    private Law law;
    private TextView bookmarkButton;
    private BookmarkRepository bookmarks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!requireSession()) {
            return;
        }

        setContentView(R.layout.activity_law_detail);

        bookmarks = new BookmarkRepository(this);
        bookmarkButton = findViewById(R.id.btnBookmark);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        law = new LawRepository(this).getLaw(getIntent().getLongExtra(EXTRA_LAW_ID, -1L));
        if (law == null) {
            showNotFound();
            return;
        }

        bindLaw(law);
        bindProvisions(law.id);
        refreshBookmark();

        bookmarkButton.setOnClickListener(v -> {
            boolean saved = bookmarks.toggle(session.getUserId(), law.id);
            refreshBookmark();
            Toast.makeText(this,
                    saved ? R.string.bookmark_added : R.string.bookmark_removed,
                    Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.tvOfficialSource).setOnClickListener(v -> openOfficialSource());
    }

    private void bindLaw(Law current) {
        setText(R.id.tvLawNumber, current.number);
        setText(R.id.tvLawTitle, current.title);
        setText(R.id.tvDescription, current.description);
        setText(R.id.tvExplanation, current.explanation + " " + current.purpose);
        setText(R.id.tvApproved, getString(R.string.date_approved, current.approved));
        setText(R.id.tvPublished, getString(R.string.date_published, current.published));
        setText(R.id.tvEffectivity, getString(R.string.effectivity, current.effectivity));
        setText(R.id.tvPenalties, current.penalties);
    }

    private void bindProvisions(long lawId) {
        LinearLayout container = findViewById(R.id.llProvisions);
        container.removeAllViews();

        List<String> provisions = new LawRepository(this).getProvisions(lawId);
        findViewById(R.id.sectionProvisions)
                .setVisibility(provisions.isEmpty() ? View.GONE : View.VISIBLE);
        if (provisions.isEmpty()) {
            return;
        }

        float density = getResources().getDisplayMetrics().density;

        for (String provision : provisions) {
            TextView item = new TextView(this);
            item.setText(getString(R.string.provision_bullet, provision));
            item.setTextColor(ContextCompat.getColor(this, R.color.text_body));
            item.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            item.setLineSpacing(4 * density, 1.0f);
            item.setPadding(0, (int) (10 * density), 0, 0);
            container.addView(item);
        }
    }

    private void refreshBookmark() {
        boolean saved = bookmarks.isBookmarked(session.getUserId(), law.id);
        bookmarkButton.setText(saved ? R.string.saved : R.string.save);
        bookmarkButton.setTextColor(ContextCompat.getColor(
                this, saved ? R.color.gold : R.color.gold_light));
    }

    private void openOfficialSource() {
        if (law.source == null || law.source.isEmpty()) {
            Toast.makeText(this, R.string.no_source, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(law.source)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show();
        }
    }

    private void showNotFound() {
        setText(R.id.tvLawNumber, getString(R.string.law_not_found));
        setText(R.id.tvLawTitle, getString(R.string.law_not_found_title));
        setText(R.id.tvDescription, getString(R.string.law_not_found_body));
        bookmarkButton.setVisibility(View.GONE);

        for (int id : emptyWhenMissing) {
            findViewById(id).setVisibility(View.GONE);
        }
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }
}
