package com.example.quizapp.ui.quiz;

import android.app.Application;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.quizapp.data.model.Question;
import com.example.quizapp.data.repository.QuizRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizViewModel extends AndroidViewModel {

    private QuizRepository repository;

    // Dữ liệu quan sát (LiveData)
    private final MutableLiveData<List<Question>> questions = new MutableLiveData<>();
    private final MutableLiveData<Integer> currentQuestionIndex = new MutableLiveData<>(0);
    private final MutableLiveData<String> timerText = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isExamFinished = new MutableLiveData<>(false); // Cờ báo hiệu nộp bài

    // Lưu trạng thái làm bài
    private Map<Integer, Integer> userAnswers = new HashMap<>(); // Key: QuestionId, Value: SelectedOption (1,2,3,4)
    private CountDownTimer timer;

    public QuizViewModel(@NonNull Application application) {
        super(application);
        repository = new QuizRepository(application);
    }

    // --- GETTER CHO UI ---
    public LiveData<List<Question>> getQuestions() { return questions; }
    public LiveData<Integer> getCurrentQuestionIndex() { return currentQuestionIndex; }
    public LiveData<String> getTimerText() { return timerText; }
    public LiveData<Boolean> getIsExamFinished() { return isExamFinished; }

    // --- LOGIC LOAD DỮ LIỆU ---
    public void loadQuestions(int examId) {
        repository.getQuestions(examId, result -> {
            new Handler(Looper.getMainLooper()).post(() -> {
                questions.setValue(result);
            });
        });
    }

    // --- LOGIC TIMER ---
    public void startTimer(int minutes) {
        long millis = minutes * 60 * 1000L;
        timer = new CountDownTimer(millis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Format thành 00:00
                long totalSeconds = millisUntilFinished / 1000;
                long m = totalSeconds / 60;
                long s = totalSeconds % 60;
                timerText.setValue(String.format("%02d:%02d", m, s));
            }

            @Override
            public void onFinish() {
                timerText.setValue("00:00");
                submitExam(); // Hết giờ tự nộp
            }
        }.start();
    }

    // --- LOGIC ĐIỀU HƯỚNG CÂU HỎI ---
    public void nextQuestion() {
        List<Question> list = questions.getValue();
        if (list != null && currentQuestionIndex.getValue() < list.size() - 1) {
            currentQuestionIndex.setValue(currentQuestionIndex.getValue() + 1);
        }
    }

    public void previousQuestion() {
        if (currentQuestionIndex.getValue() > 0) {
            currentQuestionIndex.setValue(currentQuestionIndex.getValue() - 1);
        }
    }

    // --- LOGIC LƯU ĐÁP ÁN ---
    public void selectAnswer(int questionId, int optionIndex) {
        userAnswers.put(questionId, optionIndex);
    }

    // Lấy đáp án đã chọn (để hiển thị lại khi user quay lại câu cũ)
    public int getSelectedAnswer(int questionId) {
        if (userAnswers.containsKey(questionId)) {
            return userAnswers.get(questionId);
        }
        return -1; // Chưa chọn gì
    }

    // --- LOGIC NỘP BÀI ---
    public void submitExam() {
        if (timer != null) timer.cancel();
        isExamFinished.setValue(true);
    }

    // Tính điểm (Gọi khi chuyển sang màn hình kết quả)
    public int calculateScore() {
        int score = 0;
        List<Question> list = questions.getValue();
        if (list == null) return 0;

        for (Question q : list) {
            int selected = getSelectedAnswer(q.getQuestionId());
            if (selected == q.getCorrectAnswer()) {
                score++;
            }
        }
        return score;
    }

    public int getTotalQuestions() {
        return questions.getValue() != null ? questions.getValue().size() : 0;
    }

    public void checkAndSaveResult(int examId, int score, int totalQuestions, int passThreshold) {
        if (totalQuestions == 0) return;

        // Tính phần trăm điểm đạt được
        int percentage = (int) (((float) score / totalQuestions) * 100);

        // Nếu điểm >= ngưỡng đậu thì lưu vào DB
        if (percentage >= passThreshold) {
            repository.markExamAsPassed(examId);
        }
    }

}