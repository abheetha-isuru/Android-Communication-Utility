package com.example.mobileappdevelopment;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        TextView tvLoading = findViewById(R.id.tvLoading);

        // Animate WELCOME text color
        animateWelcomeText(tvWelcome);

        // Animate loading dots
        animateLoadingDots(tvLoading);

        // Go to Login after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }

    private void animateWelcomeText(TextView textView) {
        // Simple color animation using ValueAnimator
        ValueAnimator colorAnim = ValueAnimator.ofInt(
                Color.RED,
                Color.parseColor("#FF9F43"),  // Orange
                Color.parseColor("#FECA57"),  // Yellow
                Color.parseColor("#48DBFB"),  // Blue
                Color.parseColor("#A29BFE"),  // Purple
                Color.parseColor("#FD79A8"),  // Pink
                Color.parseColor("#55EFC4"),  // Mint
                Color.RED
        );
        colorAnim.setDuration(4000);
        colorAnim.setRepeatCount(ValueAnimator.INFINITE);
        colorAnim.setRepeatMode(ValueAnimator.RESTART);
        colorAnim.addUpdateListener(animator -> {
            int color = (int) animator.getAnimatedValue();
            textView.setTextColor(color);
        });
        colorAnim.start();
    }

    private void animateLoadingDots(TextView textView) {
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            int dotCount = 0;

            @Override
            public void run() {
                dotCount = (dotCount + 1) % 4;
                String dots = "";
                for (int i = 0; i < dotCount; i++) {
                    dots += ".";
                }
                textView.setText("Loading" + dots);
                handler.postDelayed(this, 500);
            }
        });
    }
}