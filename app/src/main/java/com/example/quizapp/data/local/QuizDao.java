package com.example.quizapp.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.quizapp.data.model.Exam;
import com.example.quizapp.data.model.Question;

import java.util.List;

@Dao
public interface QuizDao {

    // 1. Lấy danh sách bài thi (HOT DATA)
    // Trả về LiveData để giao diện tự cập nhật khi có thay đổi
    @Query("SELECT * FROM exams")
    LiveData<List<Exam>> getAllExams();

    // 2. Lấy câu hỏi của 1 bài thi cụ thể (COLD DATA)
    // Chỉ lấy khi user chọn bài thi đó
    @Query("SELECT * FROM questions WHERE examId = :examId")
    List<Question> getQuestionsByExamId(int examId);

    @Query("UPDATE exams SET isPassed = 1 WHERE examId = :examId")
    void updateExamStatus(int examId);

    // Insert dữ liệu (Dùng để tạo dữ liệu mẫu)
    @Insert
    long insertExamAndGetId(Exam exam);

    @Insert
    void insertQuestion(Question question);
}