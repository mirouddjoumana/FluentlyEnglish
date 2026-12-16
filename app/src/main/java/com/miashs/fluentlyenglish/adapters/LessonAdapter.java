package com.miashs.fluentlyenglish.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.miashs.fluentlyenglish.R;
import com.miashs.fluentlyenglish.models.Lesson;

import java.util.ArrayList;
import java.util.List;

/**
 * An Adapter connects a LIST OF DATA (lessons) to a RecyclerView (the scrolling list on screen).
 * For each lesson, it creates one row (item_lesson.xml) and fills it with the lesson's data.
 */
public class LessonAdapter extends RecyclerView.Adapter<LessonAdapter.LessonViewHolder> {

    // The activity gives us a "listener": what to do when the user taps a lesson.
    public interface OnLessonClickListener {
        void onLessonClick(Lesson lesson);
    }

    private final List<Lesson> lessons = new ArrayList<>();
    private final OnLessonClickListener listener;

    public LessonAdapter(OnLessonClickListener listener) {
        this.listener = listener;
    }

    // Replace the data and tell the RecyclerView to redraw.
    public void setLessons(List<Lesson> newLessons) {
        lessons.clear();
        lessons.addAll(newLessons);
        notifyDataSetChanged();
    }

    // Step 1: create an empty row from the XML layout.
    @NonNull
    @Override
    public LessonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lesson, parent, false);
        return new LessonViewHolder(view);
    }

    // Step 2: fill the row with the data of the lesson at this position.
    @Override
    public void onBindViewHolder(@NonNull LessonViewHolder holder, int position) {
        Lesson lesson = lessons.get(position);

        holder.tvNumber.setText(String.valueOf(position + 1));
        holder.tvTitle.setText(lesson.getTitle());
        holder.tvSubtitle.setText(holder.itemView.getContext()
                .getString(R.string.lesson_number, position + 1));

        holder.itemView.setOnClickListener(v -> listener.onLessonClick(lesson));
    }

    @Override
    public int getItemCount() {
        return lessons.size();
    }

    // A ViewHolder keeps the views of one row, so we don't call findViewById again and again.
    static class LessonViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvTitle, tvSubtitle;

        LessonViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tvLessonNumber);
            tvTitle = itemView.findViewById(R.id.tvLessonItemTitle);
            tvSubtitle = itemView.findViewById(R.id.tvLessonItemSubtitle);
        }
    }
}