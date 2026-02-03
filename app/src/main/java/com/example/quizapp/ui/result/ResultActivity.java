package com.example.quizapp.ui.result;

import android.content.Intent;
import android.graphics.Color; // Nhớ import màu
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp.R;
import com.example.quizapp.ui.home.HomeActivity;

public class ResultActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // 1. Ánh xạ View (Khai báo biến tvScore ở đây)
        TextView tvScore = findViewById(R.id.tvScore);     // <-- Dòng này quan trọng
        TextView tvComment = findViewById(R.id.tvComment);
        Button btnHome = findViewById(R.id.btnHome);

        // 2. Nhận dữ liệu từ QuizActivity
        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 0);
        int passThreshold = getIntent().getIntExtra("PASS_THRESHOLD", 0);

        // 3. Hiển thị điểm số (Ghi đè lên số 8/10 mặc định)
        tvScore.setText(score + "/" + total);

        // 4. Logic kiểm tra Đậu/Trượt
        int percentage = 0;
        if (total > 0) {
            percentage = (int) (((float) score / total) * 100);
        }

        boolean isPassed = percentage >= passThreshold;

        if (isPassed) {
            tvComment.setText("XUẤT SẮC! BẠN ĐÃ ĐẬU (" + percentage + "%).");
            tvComment.setTextColor(Color.GREEN); // Màu xanh
        } else {
            tvComment.setText("Rất tiếc, bạn chưa qua (" + percentage + "%).\nCần " + passThreshold + "% để đậu.");
            tvComment.setTextColor(Color.RED);   // Màu đỏ
        }

        // 5. Xử lý nút về trang chủ
        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, HomeActivity.class);
            // Xóa toàn bộ stack cũ để user không back lại màn hình Result được nữa
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}