package com.phillaws.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.recyclerview.widget.RecyclerView;

import com.phillaws.app.R;
import com.phillaws.app.model.Law;

import java.util.ArrayList;
import java.util.List;

/**
 * Card list of Republic Acts.
 */
public class LawAdapter extends RecyclerView.Adapter<LawAdapter.LawViewHolder> {

    public interface OnLawClick {
        void onLaw(Law law);
    }

    private final List<Law> laws = new ArrayList<>();
    private final OnLawClick listener;
    private final int labelRes;
    private final int actionRes;

    public LawAdapter(OnLawClick listener) {
        this(listener, R.string.republic_act_label, R.string.view_law);
    }

    public LawAdapter(OnLawClick listener, @StringRes int labelRes, @StringRes int actionRes) {
        this.listener = listener;
        this.labelRes = labelRes;
        this.actionRes = actionRes;
    }

    public void submit(List<Law> items) {
        laws.clear();
        laws.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LawViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_law, parent, false);
        return new LawViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LawViewHolder holder, int position) {
        Law law = laws.get(position);
        holder.label.setText(labelRes);
        holder.action.setText(actionRes);
        holder.number.setText(law.number);
        holder.title.setText(law.title);
        holder.year.setText(holder.itemView.getContext()
                .getString(R.string.year_label, law.year));
        holder.itemView.setOnClickListener(v -> listener.onLaw(law));
    }

    @Override
    public int getItemCount() {
        return laws.size();
    }

    static class LawViewHolder extends RecyclerView.ViewHolder {
        final TextView label;
        final TextView number;
        final TextView title;
        final TextView year;
        final TextView action;

        LawViewHolder(@NonNull View itemView) {
            super(itemView);
            label = itemView.findViewById(R.id.tvLabel);
            number = itemView.findViewById(R.id.tvNumber);
            title = itemView.findViewById(R.id.tvTitle);
            year = itemView.findViewById(R.id.tvYear);
            action = itemView.findViewById(R.id.tvAction);
        }
    }
}
