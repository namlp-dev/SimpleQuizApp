package com.example.quizapp.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "exams")
public class Exam {
    @PrimaryKey(autoGenerate = true)
    private int examId;
    private String title;
    private String description;
    private int duration;

    // --- THÊM 2 TRƯỜNG MỚI ---
    private int passThreshold; // Tỉ lệ phần trăm cần để đậu (VD: 50, 70)
    private boolean isPassed;  // true nếu đã đậu
    // -------------------------

    // Cập nhật Constructor
    public Exam(String title, String description, int duration, int passThreshold) {
        this.title = title;
        this.description = description;
        this.duration = duration;
        this.passThreshold = passThreshold;
        this.isPassed = false; // Mặc định ban đầu là chưa đậu
    }

    // --- Getter & Setter cũ giữ nguyên ---
    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getDuration() { return duration; }

    // --- Thêm Getter/Setter cho trường mới ---
    public int getPassThreshold() { return passThreshold; }
    public void setPassThreshold(int passThreshold) { this.passThreshold = passThreshold; }
    public boolean isPassed() { return isPassed; }
    public void setPassed(boolean passed) { isPassed = passed; }
}