package com.example.quizapp.ui.login;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizapp.R;
import com.example.quizapp.ui.home.HomeActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etName, etStudentId;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Ánh xạ View
        etName = findViewById(R.id.etName);
        etStudentId = findViewById(R.id.etStudentId);
        btnLogin = findViewById(R.id.btnLogin);

        // Kiểm tra nếu đã đăng nhập trước đó thì vào thẳng Home (Optional - nâng cao trải nghiệm)
        checkLoginStatus();

        btnLogin.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String name = etName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        // Validate dữ liệu
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(studentId)) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lưu thông tin vào SharedPreferences
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("NAME", name);
        editor.putString("STUDENT_ID", studentId);
        editor.apply();

        // Chuyển sang màn hình Home
        navigateToHome();
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        startActivity(intent);
        finish(); // Đóng màn hình Login để user không back lại được
    }

    private void checkLoginStatus() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String savedName = prefs.getString("NAME", null);
        if (savedName != null) {
            // Nếu muốn tự động đăng nhập thì bỏ comment dòng dưới
            // navigateToHome();

            // Hiện tại cứ điền sẵn text cho tiện test
            etName.setText(savedName);
            etStudentId.setText(prefs.getString("STUDENT_ID", ""));
        }
    }
}