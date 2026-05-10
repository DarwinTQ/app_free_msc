package com.freemsc.app.ui.splash;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.freemsc.app.R;
import com.freemsc.app.data.repository.AuthRepository;
import com.freemsc.app.ui.auth.LoginActivity;
import com.freemsc.app.ui.main.MainActivity;

public class SplashActivity extends AppCompatActivity {

    private TextView logoText;
    private TextView subtitleText;
    private AuthRepository authRepository;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_splash);

            logoText = findViewById(R.id.splash_logo);
            subtitleText = findViewById(R.id.splash_subtitle);
            authRepository = new AuthRepository(this);

            animateLogo();
        } catch (Exception e) {
            Log.e("SplashActivity", "Error in onCreate", e);
            navigate();
        }
    }

    private void animateLogo() {
        logoText.setAlpha(0f);
        logoText.setTranslationY(50f);
        subtitleText.setAlpha(0f);

        ObjectAnimator fadeInLogo = ObjectAnimator.ofFloat(logoText, "alpha", 0f, 1f);
        fadeInLogo.setDuration(800);
        fadeInLogo.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator translateLogo = ObjectAnimator.ofFloat(logoText, "translationY", 50f, 0f);
        translateLogo.setDuration(800);
        translateLogo.setInterpolator(new AccelerateDecelerateInterpolator());

        fadeInLogo.start();
        translateLogo.start();

        logoText.postDelayed(() -> {
            if (!isFinishing()) {
                ObjectAnimator fadeInSubtitle = ObjectAnimator.ofFloat(subtitleText, "alpha", 0f, 1f);
                fadeInSubtitle.setDuration(600);
                fadeInSubtitle.setInterpolator(new AccelerateDecelerateInterpolator());
                fadeInSubtitle.start();
            }
        }, 500);

        logoText.postDelayed(this::navigate, 2000);
    }

    private void navigate() {
        if (navigated || isFinishing()) return;
        navigated = true;

        try {
            boolean isLoggedIn = authRepository != null && authRepository.isLoggedIn();
            Intent intent = isLoggedIn
                    ? new Intent(SplashActivity.this, MainActivity.class)
                    : new Intent(SplashActivity.this, LoginActivity.class);

            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        } catch (Exception e) {
            Log.e("SplashActivity", "Navigation error", e);
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}
