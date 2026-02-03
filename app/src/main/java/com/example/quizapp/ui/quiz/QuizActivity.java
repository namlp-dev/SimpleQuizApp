package com.example.quizapp.ui.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.quizapp.R;
import com.example.quizapp.data.model.Question;
import com.example.quizapp.ui.home.HomeActivity;
import com.example.quizapp.ui.result.ResultActivity;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private QuizViewModel quizViewModel;
    private int examId;
    private String examTitle;
    private int duration;
    private int passThreshold;

    // UI
    private TextView tvTimer, tvProgress, tvQuestionContent;
    private RadioGroup radioGroup;
    private RadioButton rbA, rbB, rbC, rbD;
    private Button btnNext, btnBack, btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // 1. Nhận dữ liệu
        Intent intent = getIntent();
        examId = intent.getIntExtra("EXAM_ID", -1);
        examTitle = intent.getStringExtra("EXAM_TITLE");
        duration = intent.getIntExtra("EXAM_DURATION", 0);
        passThreshold = intent.getIntExtra("PASS_THRESHOLD", 50);

        initViews();
        quizViewModel = new ViewModelProvider(this).get(QuizViewModel.class);

        // 2. Quan sát dữ liệu từ ViewModel
        observeViewModel();

        // 3. Xử lý sự kiện click nút bấm
        setupListeners();

        // 4. Hiện Popup
        showExamInfoDialog();
    }

    private void initViews() {
        tvTimer = findViewById(R.id.tvTimer);
        tvProgress = findViewById(R.id.tvProgress);
        tvQuestionContent = findViewById(R.id.tvQuestionContent);
        radioGroup = findViewById(R.id.radioGroup);
        rbA = findViewById(R.id.rbOptionA);
        rbB = findViewById(R.id.rbOptionB);
        rbC = findViewById(R.id.rbOptionC);
        rbD = findViewById(R.id.rbOptionD);
        btnNext = findViewById(R.id.btnNext);
        btnBack = findViewById(R.id.btnBack);
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void observeViewModel() {
        // Khi danh sách câu hỏi tải xong -> hiện câu đầu tiên
        quizViewModel.getQuestions().observe(this, questions -> {
            if (questions != null && !questions.isEmpty()) {
                displayQuestion(0);
                quizViewModel.startTimer(duration); // Bắt đầu tính giờ
            }
        });

        // Khi chỉ số câu hỏi thay đổi -> hiển thị câu hỏi mới
        quizViewModel.getCurrentQuestionIndex().observe(this, index -> {
            displayQuestion(index);
        });

        // Cập nhật đồng hồ
        quizViewModel.getTimerText().observe(this, time -> tvTimer.setText(time));

        // Khi nộp bài -> Chuyển màn hình (Tạm thời hiện Toast điểm số)
        // Trong QuizActivity.java -> observeViewModel()

        quizViewModel.getIsExamFinished().observe(this, isFinished -> {
            if (isFinished) {
                int score = quizViewModel.calculateScore();
                int total = quizViewModel.getTotalQuestions();

                // 1. Lưu trạng thái vào DB nếu đậu
                quizViewModel.checkAndSaveResult(examId, score, total, passThreshold);

                // 2. Chuyển sang màn hình Result
                Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
                intent.putExtra("SCORE", score);
                intent.putExtra("TOTAL", total);
                intent.putExtra("PASS_THRESHOLD", passThreshold); // Truyền ngưỡng đậu sang màn Result
                startActivity(intent);
                finish();
            }
        });
    }

    private void setupListeners() {
        btnNext.setOnClickListener(v -> quizViewModel.nextQuestion());
        btnBack.setOnClickListener(v -> quizViewModel.previousQuestion());

        btnSubmit.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Nộp bài")
                    .setMessage("Bạn có chắc chắn muốn nộp bài không?")
                    .setPositiveButton("Nộp ngay", (d, w) -> quizViewModel.submitExam())
                    .setNegativeButton("Làm tiếp", null)
                    .show();
        });

        // Xử lý khi chọn đáp án
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int selectedOption = -1;
            if (checkedId == R.id.rbOptionA) selectedOption = 1;
            else if (checkedId == R.id.rbOptionB) selectedOption = 2;
            else if (checkedId == R.id.rbOptionC) selectedOption = 3;
            else if (checkedId == R.id.rbOptionD) selectedOption = 4;

            List<Question> questions = quizViewModel.getQuestions().getValue();
            Integer currentIndex = quizViewModel.getCurrentQuestionIndex().getValue();

            if (selectedOption != -1 && questions != null && currentIndex != null) {
                int questionId = questions.get(currentIndex).getQuestionId();
                quizViewModel.selectAnswer(questionId, selectedOption);
            }
        });
    }

    private void displayQuestion(int index) {
        List<Question> questions = quizViewModel.getQuestions().getValue();
        if (questions == null || index < 0 || index >= questions.size()) return;

        Question q = questions.get(index);

        // Cập nhật text
        tvProgress.setText("Câu " + (index + 1) + "/" + questions.size());
        tvQuestionContent.setText(q.getContent());
        rbA.setText("A. " + q.getOptionA());
        rbB.setText("B. " + q.getOptionB());
        rbC.setText("C. " + q.getOptionC());
        rbD.setText("D. " + q.getOptionD());

        // QUAN TRỌNG: Xóa lựa chọn cũ của RadioGroup trước
        radioGroup.setOnCheckedChangeListener(null); // Tạm ngắt listener để tránh trigger sai
        radioGroup.clearCheck();

        // Khôi phục đáp án đã chọn (nếu có)
        int selectedOption = quizViewModel.getSelectedAnswer(q.getQuestionId());
        if (selectedOption == 1) rbA.setChecked(true);
        else if (selectedOption == 2) rbB.setChecked(true);
        else if (selectedOption == 3) rbC.setChecked(true);
        else if (selectedOption == 4) rbD.setChecked(true);

        // Bật lại listener
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int newSelected = -1;
            if (checkedId == R.id.rbOptionA) newSelected = 1;
            else if (checkedId == R.id.rbOptionB) newSelected = 2;
            else if (checkedId == R.id.rbOptionC) newSelected = 3;
            else if (checkedId == R.id.rbOptionD) newSelected = 4;

            quizViewModel.selectAnswer(q.getQuestionId(), newSelected);
        });

        // Ẩn/Hiện nút Back/Next cho hợp lý
        btnBack.setEnabled(index > 0);
        btnNext.setText(index == questions.size() - 1 ? "HẾT" : "Kế tiếp");
        btnNext.setEnabled(index < questions.size() - 1);
    }

    private void showExamInfoDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chuẩn bị làm bài");
        builder.setMessage("Bài thi: " + examTitle + "\nThời gian: " + duration + " phút\n\nNhấn 'Bắt đầu' để tính giờ.");
        builder.setCancelable(false);
        builder.setPositiveButton("BẮT ĐẦU", (dialog, which) -> {
            // Chỉ khi bấm Bắt đầu mới load câu hỏi (Cold Data)
            quizViewModel.loadQuestions(examId);
        });
        builder.setNegativeButton("HỦY", (dialog, which) -> finish());
        builder.show();
    }
}