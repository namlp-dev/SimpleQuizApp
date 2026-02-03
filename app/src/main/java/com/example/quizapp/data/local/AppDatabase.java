package com.example.quizapp.data.local;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.quizapp.data.model.Exam;
import com.example.quizapp.data.model.Question;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Exam.class, Question.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract QuizDao quizDao();

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // Context để đọc Assets
    private static Context appContext;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    appContext = context.getApplicationContext(); // Lưu context lại
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "quiz_database")
                            .addCallback(sRoomDatabaseCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                QuizDao dao = INSTANCE.quizDao();

                // --- LOGIC ĐỌC JSON MỚI ---
                try {
                    // 1. Đọc file từ Assets
                    InputStream inputStream = appContext.getAssets().open("quiz_data.json");
                    InputStreamReader reader = new InputStreamReader(inputStream);

                    // 2. Dùng GSON parse dữ liệu
                    Gson gson = new Gson();
                    Type listType = new TypeToken<List<JsonExam>>(){}.getType();
                    List<JsonExam> jsonExams = gson.fromJson(reader, listType);

                    // 3. Đổ vào Database
                    for (JsonExam jExam : jsonExams) {
                        // Tạo đối tượng Exam Entity và lưu
                        Exam exam = new Exam(jExam.title, jExam.description, jExam.duration, jExam.passThreshold);
                        // Lưu Exam và lấy ID vừa tạo (Room sẽ trả về long rowId)
                        long examId = dao.insertExamAndGetId(exam);

                        // Lưu danh sách câu hỏi của Exam đó
                        if (jExam.questions != null) {
                            for (JsonQuestion jQuestion : jExam.questions) {
                                Question question = new Question(
                                        (int) examId,
                                        jQuestion.content,
                                        jQuestion.optionA, jQuestion.optionB, jQuestion.optionC, jQuestion.optionD,
                                        jQuestion.correctAnswer
                                );
                                dao.insertQuestion(question);
                            }
                        }
                    }
                    reader.close();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }
    };

    // --- CÁC CLASS PHỤ TRỢ (DTO) ĐỂ HỨNG DỮ LIỆU JSON ---
    // (GSON sẽ map tự động vào các biến này nếu tên trùng với file json)
    private static class JsonExam {
        String title;
        String description;
        int duration;
        int passThreshold;
        List<JsonQuestion> questions;
    }

    private static class JsonQuestion {
        String content;
        String optionA;
        String optionB;
        String optionC;
        String optionD;
        int correctAnswer;
    }
}