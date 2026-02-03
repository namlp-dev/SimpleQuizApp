package com.example.quizapp.data.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.quizapp.data.local.AppDatabase;
import com.example.quizapp.data.local.QuizDao;
import com.example.quizapp.data.model.Exam;
import com.example.quizapp.data.model.Question;
import java.util.List;

public class QuizRepository {

    private QuizDao quizDao;
    private LiveData<List<Exam>> allExams;

    public QuizRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        quizDao = db.quizDao();
        allExams = quizDao.getAllExams(); // Load Hot Data ngay lập tức
    }

    // 1. HOT DATA: Lấy danh sách bài thi để hiển thị ở Home
    public LiveData<List<Exam>> getAllExams() {
        return allExams;
    }

    // 2. COLD DATA: Lấy câu hỏi chi tiết.
    // Vì truy vấn này nặng, ta phải tạo interface Callback để trả về kết quả sau khi xử lý xong
    public interface QuestionsCallback {
        void onLoaded(List<Question> questions);
    }

    public void getQuestions(int examId, QuestionsCallback callback) {
        // Chạy trên luồng phụ (background thread)
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Question> questions = quizDao.getQuestionsByExamId(examId);
            // Trả về kết quả (được gọi từ luồng phụ, nên UI cần lưu ý khi hứng)
            callback.onLoaded(questions);
        });
    }

    public void markExamAsPassed(int examId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            quizDao.updateExamStatus(examId);
        });
    }
}