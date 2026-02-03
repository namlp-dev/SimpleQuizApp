package com.example.quizapp.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.quizapp.R;
import com.example.quizapp.data.model.Exam;
import java.util.ArrayList;
import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    private List<Exam> exams = new ArrayList<>();
    private OnItemClickListener listener;

    // Interface để xử lý sự kiện click vào bài thi
    public interface OnItemClickListener {
        void onItemClick(Exam exam);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setExams(List<Exam> exams) {
        this.exams = exams;
        notifyDataSetChanged(); // Cập nhật lại giao diện khi có dữ liệu mới
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exam, parent, false);
        return new ExamViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        Exam currentExam = exams.get(position);
        holder.tvTitle.setText(currentExam.getTitle());
        holder.tvDescription.setText(currentExam.getDescription());
        holder.tvDuration.setText(currentExam.getDuration() + " phút");

        if (currentExam.isPassed()) {
            holder.tvStatusPassed.setVisibility(View.VISIBLE);
        } else {
            holder.tvStatusPassed.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return exams.size();
    }

    class ExamViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTitle;
        private TextView tvDescription;
        private TextView tvDuration;
        private TextView tvStatusPassed;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvExamTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            tvStatusPassed = itemView.findViewById(R.id.tvStatusPassed);

            // Bắt sự kiện click
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(exams.get(position));
                }
            });
        }
    }
}