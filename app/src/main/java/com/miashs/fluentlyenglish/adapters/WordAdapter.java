package com.miashs.fluentlyenglish.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.R;
import com.miashs.fluentlyenglish.models.Word;

import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.WordViewHolder> {

    public interface OnWordClickListener {
        void onWordClick(Word word);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Word word);
    }

    private List<Word> wordList;
    private final OnWordClickListener listener;
    private OnDeleteClickListener deleteListener;

    public WordAdapter(List<Word> wordList, OnWordClickListener listener) {
        this.wordList = wordList;
        this.listener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void updateList(List<Word> newList) {
        this.wordList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_word, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        Word word = wordList.get(position);
        holder.tvTerm.setText(word.term);
        holder.tvTranslation.setText(word.translation);
        holder.tvLevel.setText(word.level);

        holder.itemView.setOnClickListener(v -> listener.onWordClick(word));

        if (deleteListener != null) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick(word));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return wordList == null ? 0 : wordList.size();
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        TextView tvTerm, tvTranslation, tvLevel;
        ImageButton btnDelete;

        WordViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTerm = itemView.findViewById(R.id.tvItemTerm);
            tvTranslation = itemView.findViewById(R.id.tvItemTranslation);
            tvLevel = itemView.findViewById(R.id.tvItemLevel);
            btnDelete = itemView.findViewById(R.id.btnItemDelete);
        }
    }
}