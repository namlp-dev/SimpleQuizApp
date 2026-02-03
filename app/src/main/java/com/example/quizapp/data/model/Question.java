package com.example.quizapp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions",
        foreignKeys = @ForeignKey(entity = Exam.class,
                parentColumns = "examId",
                childColumns = "examId",
                onDelete = ForeignKey.CASCADE)) // Xóa bài thi -> Xóa luôn câu hỏi
public class Question {
    @PrimaryKey(autoGenerate = true)
    private int questionId;

    private int examId;          // Khóa ngoại trỏ về bài thi
    private String content;      // Nội dung câu hỏi
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private int correctAnswer;   // Quy định: 1=A, 2=B, 3=C, 4=D

    // Constructor
    public Question(int examId, String content, String optionA, String optionB, String optionC, String optionD, int correctAnswer) {
        this.examId = examId;
        this.content = content;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
    }

    // Getter & Setter
    public int getQuestionId() { return questionId; }
    public void setQuestionId(int questionId) { this.questionId = questionId; }

    public int getExamId() { return examId; }
    public String getContent() { return content; }
    public String getOptionA() { return optionA; }
    public String getOptionB() { return optionB; }
    public String getOptionC() { return optionC; }
    public String getOptionD() { return optionD; }
    public int getCorrectAnswer() { return correctAnswer; }
}