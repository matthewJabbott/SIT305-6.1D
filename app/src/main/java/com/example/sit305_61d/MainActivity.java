package com.example.sit305_61d;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sit305_61d.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db = new DatabaseHelper(this);

        // Get session
        String name = getSharedPreferences("UserPrefs", MODE_PRIVATE).getString("current_user", "");
        User user = db.getUser(name);

        // 1. ROUTING LOGIC
        if (name.isEmpty() || user == null) {
            navigateTo(LoginActivity.class);
            return;
        }

        String interests = user.getInterests();

        // If NO interests, go to Setup
        if (interests == null || interests.isEmpty()) {
            navigateTo(SetupActivity.class);
            return;
        }

        // If MULTIPLE interests (has a comma), force Topic Selection
        if (interests.contains(",")) {
            navigateTo(TopicSelectionActivity.class);
            return;
        }

        // 2. NORMAL MAIN ACTIVITY LOGIC (Only runs if exactly one topic is set)
        binding.tvSubtitle.setText(getString(R.string.current_focus_format, interests));
        binding.tvWelcomeTitle.setText(getString(R.string.ai_tutor_title, interests));

        binding.btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LessonActivity.class);
            intent.putExtra("SELECTED_TASK", interests);
            startActivity(intent);
        });

        binding.tvSubtitle.setOnClickListener(v -> navigateTo(TopicSelectionActivity.class));

        binding.btnLogout.setOnClickListener(v -> logout());
    }

    /**
     * Helper to reduce boilerplate and handle the finish() call for routing
     */
    private void navigateTo(Class<?> destination) {
        startActivity(new Intent(this, destination));
        finish();
    }

    private void logout() {
        SharedPreferences preferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        preferences.edit().clear().apply();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}