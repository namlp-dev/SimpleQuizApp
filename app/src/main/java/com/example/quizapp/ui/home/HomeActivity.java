package com.example.quizapp.ui.home;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quizapp.R;
import com.example.quizapp.data.model.Exam;
import com.example.quizapp.ui.quiz.QuizActivity; // Sẽ báo đỏ vì chưa tạo file này, cứ để đó lát tạo sau.

public class HomeActivity extends AppCompatActivity {

    private HomeViewModel homeViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Hiển thị tên người dùng
        TextView tvWelcome = findViewById(R.id.tvWelcome);
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String name = prefs.getString("NAME", "Bạn");
        tvWelcome.setText("Xin chào, " + name + "!");

        // 2. Cấu hình RecyclerView
        RecyclerView recyclerView = findViewById(R.id.rvExams);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);

        final ExamAdapter adapter = new ExamAdapter();
        recyclerView.setAdapter(adapter);

        // 3. Kết nối ViewModel
        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // Quan sát dữ liệu: Khi Database load xong, nó sẽ tự update vào Adapter
        homeViewModel.getAllExams().observe(this, exams -> {
            adapter.setExams(exams);
        });

        // 4. Xử lý khi bấm vào một bài thi
        // Trong HomeActivity.java -> onCreate -> adapter.setOnItemClickListener

        adapter.setOnItemClickListener(exam -> {
            Intent intent = new Intent(HomeActivity.this, QuizActivity.class);
            // Truyền các thông tin cần thiết sang QuizActivity
            // Trong adapter.setOnItemClickListener
            intent.putExtra("EXAM_ID", exam.getExamId());
            intent.putExtra("EXAM_TITLE", exam.getTitle());
            intent.putExtra("EXAM_DURATION", exam.getDuration());
            intent.putExtra("PASS_THRESHOLD", exam.getPassThreshold());

            startActivity(intent);
        });
    }
}