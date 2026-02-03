package com.example.quizapp.ui.home;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.quizapp.data.model.Exam;
import com.example.quizapp.data.repository.QuizRepository;
import java.util.List;

public class HomeViewModel extends AndroidViewModel {

    private QuizRepository repository;
    private LiveData<List<Exam>> allExams;

    public HomeViewModel(@NonNull Application application) {
        super(application);
        repository = new QuizRepository(application);
        allExams = repository.getAllExams();
    }

    public LiveData<List<Exam>> getAllExams() {
        return allExams;
    }
}