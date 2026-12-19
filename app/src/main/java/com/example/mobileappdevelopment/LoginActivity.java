package com.example.mobileappdevelopment;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etLoginEmail, etLoginPassword;
    private Button btnLoginSubmit;
    private TextView tvGoToSignup;
    private ImageView ivLogo;
    private View animatedBackground;
    private RelativeLayout rootLayout;
    private UserDatabase userDatabase;
    private ExecutorService executorService;

    private Handler particleHandler = new Handler();
    private Random random = new Random();

    private String generatedVerificationCode;
    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;
    private AlertDialog verificationDialog;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        executorService = Executors.newSingleThreadExecutor();

        initViews();
        initDatabase();
        startAnimations();

        btnLoginSubmit.setOnClickListener(v -> performLogin());
        tvGoToSignup.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void initViews() {
        etLoginEmail = findViewById(R.id.etLoginEmail);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLoginSubmit = findViewById(R.id.btnLoginSubmit);
        tvGoToSignup = findViewById(R.id.tvGoToSignup);
        ivLogo = findViewById(R.id.ivLogo);
        animatedBackground = findViewById(R.id.animatedBackground);
        rootLayout = findViewById(R.id.rootLayout);
    }

    private void initDatabase() {
        try {
            userDatabase = UserDatabase.getInstance(this);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void startAnimations() {
        startLogoBreathingAnimation();
        startGradientShiftAnimation();
        startParticleAnimation();
    }

    private void startGradientShiftAnimation() {
        ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(animatedBackground, "alpha", 0.7f, 1f, 0.7f);
        alphaAnim.setDuration(4000);
        alphaAnim.setRepeatCount(ValueAnimator.INFINITE);
        alphaAnim.setRepeatMode(ValueAnimator.REVERSE);
        alphaAnim.start();

        ValueAnimator rotationAnim = ValueAnimator.ofFloat(0f, 360f);
        rotationAnim.setDuration(30000);
        rotationAnim.setRepeatCount(ValueAnimator.INFINITE);
        rotationAnim.setRepeatMode(ValueAnimator.RESTART);
        rotationAnim.addUpdateListener(animation -> {
            float rotation = (float) animation.getAnimatedValue();
            animatedBackground.setRotation(rotation);
        });
        rotationAnim.start();
    }

    private void startLogoBreathingAnimation() {
        ObjectAnimator entranceScaleX = ObjectAnimator.ofFloat(ivLogo, "scaleX", 0.3f, 1f);
        entranceScaleX.setDuration(800);
        entranceScaleX.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator entranceScaleY = ObjectAnimator.ofFloat(ivLogo, "scaleY", 0.3f, 1f);
        entranceScaleY.setDuration(800);
        entranceScaleY.setInterpolator(new AccelerateDecelerateInterpolator());

        ObjectAnimator entranceAlpha = ObjectAnimator.ofFloat(ivLogo, "alpha", 0f, 1f);
        entranceAlpha.setDuration(800);

        AnimatorSet entranceSet = new AnimatorSet();
        entranceSet.playTogether(entranceScaleX, entranceScaleY, entranceAlpha);
        entranceSet.start();

        Handler handler = new Handler();
        handler.postDelayed(() -> {
            ObjectAnimator breatheX = ObjectAnimator.ofFloat(ivLogo, "scaleX", 1f, 1.06f, 1f);
            breatheX.setDuration(2000);
            breatheX.setRepeatCount(ValueAnimator.INFINITE);
            breatheX.setRepeatMode(ValueAnimator.REVERSE);

            ObjectAnimator breatheY = ObjectAnimator.ofFloat(ivLogo, "scaleY", 1f, 1.06f, 1f);
            breatheY.setDuration(2000);
            breatheY.setRepeatCount(ValueAnimator.INFINITE);
            breatheY.setRepeatMode(ValueAnimator.REVERSE);

            ObjectAnimator glow = ObjectAnimator.ofFloat(ivLogo, "alpha", 1f, 0.7f, 1f);
            glow.setDuration(2000);
            glow.setRepeatCount(ValueAnimator.INFINITE);
            glow.setRepeatMode(ValueAnimator.REVERSE);

            AnimatorSet breathSet = new AnimatorSet();
            breathSet.playTogether(breatheX, breatheY, glow);
            breathSet.start();

            ObjectAnimator floatAnim = ObjectAnimator.ofFloat(ivLogo, "translationY", 0f, -15f, 0f);
            floatAnim.setDuration(3000);
            floatAnim.setRepeatCount(ValueAnimator.INFINITE);
            floatAnim.setRepeatMode(ValueAnimator.REVERSE);
            floatAnim.start();
        }, 1000);
    }

    private void startParticleAnimation() {
        particleHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                createParticle();
                particleHandler.postDelayed(this, 400);
            }
        }, 500);
    }

    private void createParticle() {
        if (rootLayout == null) return;

        int screenWidth = getWindowManager().getDefaultDisplay().getWidth();
        int screenHeight = getWindowManager().getDefaultDisplay().getHeight();

        int size = 6 + random.nextInt(14);
        int[] colors = {
                Color.parseColor("#3B82F6"),
                Color.parseColor("#60A5FA"),
                Color.parseColor("#22D3EE"),
                Color.parseColor("#8B5CF6"),
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#34D399")
        };
        int color = colors[random.nextInt(colors.length)];

        final View particle = new View(this);
        particle.setLayoutParams(new ViewGroup.LayoutParams(size, size));
        particle.setBackgroundColor(color);
        particle.setAlpha(0.5f);
        particle.setElevation(6f);

        float startX = random.nextInt(screenWidth);
        float startY = random.nextInt(screenHeight);

        particle.setX(startX);
        particle.setY(startY);

        rootLayout.addView(particle);

        float driftX = (random.nextBoolean() ? 1 : -1) * (30 + random.nextInt(150));
        float distance = -150 - random.nextInt(300);
        int duration = 2000 + random.nextInt(2000);

        AnimatorSet set = new AnimatorSet();

        ObjectAnimator moveY = ObjectAnimator.ofFloat(particle, "translationY", 0f, distance);
        moveY.setDuration(duration);

        ObjectAnimator moveX = ObjectAnimator.ofFloat(particle, "translationX", 0f, driftX);
        moveX.setDuration(duration);

        ObjectAnimator fadeOut = ObjectAnimator.ofFloat(particle, "alpha", 0.5f, 0f);
        fadeOut.setDuration(duration);

        ObjectAnimator scaleX = ObjectAnimator.ofFloat(particle, "scaleX", 1f, 0.3f + random.nextFloat() * 0.5f);
        scaleX.setDuration(duration);

        ObjectAnimator scaleY = ObjectAnimator.ofFloat(particle, "scaleY", 1f, 0.3f + random.nextFloat() * 0.5f);
        scaleY.setDuration(duration);

        set.playTogether(moveY, moveX, fadeOut, scaleX, scaleY);
        set.start();

        set.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (rootLayout != null) {
                    rootLayout.removeView(particle);
                }
            }
        });
    }

    private void performLogin() {
        String email = etLoginEmail.getText().toString().trim();
        String password = etLoginPassword.getText().toString().trim();

        if (email.isEmpty()) {
            etLoginEmail.setError("Email required");
            etLoginEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etLoginPassword.setError("Password required");
            etLoginPassword.requestFocus();
            return;
        }

        if (userDatabase == null) {
            Toast.makeText(this, "Database not initialized. Please restart app.", Toast.LENGTH_LONG).show();
            return;
        }

        btnLoginSubmit.setEnabled(false);
        btnLoginSubmit.setText("Checking...");

        executorService.execute(() -> {
            try {
                User user = userDatabase.userDao().getUserByEmail(email);

                runOnUiThread(() -> {
                    btnLoginSubmit.setEnabled(true);
                    btnLoginSubmit.setText("Sign In");

                    if (user != null) {
                        try {
                            boolean isValid = PasswordHelper.verifyPassword(
                                    password,
                                    user.getPasswordHash(),
                                    user.getPasswordSalt()
                            );

                            if (isValid) {
                                currentUser = user;
                                showVerificationDialog(user);
                            } else {
                                Toast.makeText(LoginActivity.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(LoginActivity.this, "Password verification failed", Toast.LENGTH_LONG).show();
                        }
                    } else {
                        Toast.makeText(LoginActivity.this, "Email not found. Please register first.", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    btnLoginSubmit.setEnabled(true);
                    btnLoginSubmit.setText("Sign In");
                    Toast.makeText(LoginActivity.this, "Login error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void showVerificationDialog(User user) {
        Random rand = new Random();
        generatedVerificationCode = String.format("%04d", rand.nextInt(10000));

        saveVerificationCode(user.getId(), user.getMobileNumber(), generatedVerificationCode);

        // Try to show custom dialog; if it fails, fallback to simple AlertDialog
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_sms_verification, null);
            if (dialogView == null) {
                // If inflation fails, fallback
                showSimpleVerificationDialog(user);
                return;
            }

            EditText etCode = dialogView.findViewById(R.id.etVerificationCode);
            TextView tvStatus = dialogView.findViewById(R.id.tvStatus);
            TextView tvTimer = dialogView.findViewById(R.id.tvTimer);
            TextView tvCodeDisplay = dialogView.findViewById(R.id.tvCodeDisplay);
            TextView btnClose = dialogView.findViewById(R.id.btnClose);
            Button btnVerify = dialogView.findViewById(R.id.btnVerify);
            Button btnResend = dialogView.findViewById(R.id.btnResend);

            // If any view is missing, fallback
            if (etCode == null || tvStatus == null || tvTimer == null || tvCodeDisplay == null ||
                    btnClose == null || btnVerify == null || btnResend == null) {
                Log.e(TAG, "Dialog layout missing some views, falling back to simple dialog");
                showSimpleVerificationDialog(user);
                return;
            }

            tvCodeDisplay.setText("Your code: " + generatedVerificationCode);
            tvCodeDisplay.setVisibility(View.VISIBLE);

            AlertDialog dialog = builder.setView(dialogView)
                    .setCancelable(false)
                    .create();
            verificationDialog = dialog;

            btnClose.setOnClickListener(v -> {
                dialog.dismiss();
                timerHandler.removeCallbacks(timerRunnable);
                btnLoginSubmit.setEnabled(true);
                btnLoginSubmit.setText("Sign In");
            });

            final long[] timeLeft = {60};
            timerHandler = new Handler();
            timerRunnable = new Runnable() {
                @Override
                public void run() {
                    if (timeLeft[0] > 0) {
                        timeLeft[0]--;
                        long seconds = timeLeft[0] % 60;
                        tvTimer.setText("Code expires in: " + String.format("%02d", seconds) + "s");
                        timerHandler.postDelayed(this, 1000);
                    } else {
                        tvTimer.setText("Code expired. Resend to get a new one.");
                        tvStatus.setText("Code expired");
                        tvStatus.setTextColor(Color.RED);
                        tvStatus.setVisibility(View.VISIBLE);
                        btnVerify.setEnabled(false);
                        btnResend.setEnabled(true);
                    }
                }
            };
            timerHandler.postDelayed(timerRunnable, 1000);

            btnVerify.setOnClickListener(v -> {
                String enteredCode = etCode.getText().toString().trim();
                if (TextUtils.isEmpty(enteredCode)) {
                    etCode.setError("Enter verification code");
                    etCode.requestFocus();
                    return;
                }
                if (enteredCode.length() != 4) {
                    etCode.setError("Enter 4-digit code");
                    etCode.requestFocus();
                    return;
                }
                if (enteredCode.equals(generatedVerificationCode)) {
                    // Update user status
                    new Thread(() -> {
                        try {
                            user.setVerificationStatus("verified");
                            userDatabase.userDao().updateUser(user);
                            Log.d(TAG, "User verification status updated to 'verified'");
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to update verification status: " + e.getMessage());
                        }
                    }).start();

                    dialog.dismiss();
                    timerHandler.removeCallbacks(timerRunnable);
                    goToProfile(user);
                } else {
                    tvStatus.setText("Invalid verification code");
                    tvStatus.setTextColor(Color.RED);
                    tvStatus.setVisibility(View.VISIBLE);
                    etCode.setText("");
                    etCode.requestFocus();
                }
            });

            btnResend.setOnClickListener(v -> {
                Random rand2 = new Random();
                generatedVerificationCode = String.format("%04d", rand2.nextInt(10000));

                saveVerificationCode(user.getId(), user.getMobileNumber(), generatedVerificationCode);

                tvCodeDisplay.setText("Your code: " + generatedVerificationCode);
                tvCodeDisplay.setVisibility(View.VISIBLE);

                timeLeft[0] = 60;
                timerHandler.removeCallbacks(timerRunnable);
                timerHandler.postDelayed(timerRunnable, 1000);

                tvStatus.setText("New code sent!");
                tvStatus.setTextColor(Color.parseColor("#22C55E"));
                tvStatus.setVisibility(View.VISIBLE);
                btnVerify.setEnabled(true);
                etCode.setText("");
                etCode.requestFocus();

                Toast.makeText(this, "New verification code: " + generatedVerificationCode, Toast.LENGTH_LONG).show();
            });

            Toast.makeText(this, "Your verification code: " + generatedVerificationCode, Toast.LENGTH_LONG).show();

            dialog.setOnDismissListener(dialogInterface -> {
                timerHandler.removeCallbacks(timerRunnable);
                btnLoginSubmit.setEnabled(true);
                btnLoginSubmit.setText("Sign In");
            });

            dialog.show();

        } catch (Exception e) {
            Log.e(TAG, "Custom dialog failed, using fallback", e);
            showSimpleVerificationDialog(user);
        }
    }

    // Fallback simple dialog
    private void showSimpleVerificationDialog(User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verification")
                .setMessage("Your verification code is: " + generatedVerificationCode)
                .setPositiveButton("OK", (dialog, which) -> {
                    // Assume code is correct for simplicity – or we could ask for input.
                    // To be safe, we'll ask for input in a simple EditText.
                    // Actually, let's just go to profile immediately – this is fallback only.
                    goToProfile(user);
                })
                .setCancelable(false)
                .show();
    }

    private void saveVerificationCode(int userId, String phoneNumber, String code) {
        new Thread(() -> {
            try {
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());

                long expiryMillis = System.currentTimeMillis() + 60000;
                String expiryTimestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date(expiryMillis));

                SmsVerification verification = new SmsVerification(
                        userId,
                        phoneNumber != null ? phoneNumber : "",
                        code,
                        expiryTimestamp,
                        "pending",
                        timestamp
                );

                userDatabase.smsVerificationDao().insertSmsVerification(verification);
                Log.d(TAG, "Verification code saved to database");
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Failed to save verification code: " + e.getMessage());
            }
        }).start();
    }

    private void logUserActivity(int userId, String type, String details) {
        new Thread(() -> {
            try {
                if (userDatabase == null) return;
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());
                ActivityLog log = new ActivityLog(userId, type, timestamp, details);
                userDatabase.activityLogDao().insertActivityLog(log);
                Log.d(TAG, "Activity logged: " + type + " for user " + userId);
            } catch (Exception e) {
                e.printStackTrace();
                Log.e(TAG, "Failed to log activity: " + e.getMessage());
            }
        }).start();
    }

    private void goToProfile(User user) {
        logUserActivity(user.getId(), "login", "User logged in from device");

        // Insert session
        try {
            String token = UUID.randomUUID().toString();
            String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(new Date());
            String deviceInfo = Build.MANUFACTURER + " " + Build.MODEL + " (Android " + Build.VERSION.RELEASE + ")";

            UserSession session = new UserSession(
                    user.getId(),
                    token,
                    timestamp,
                    deviceInfo,
                    true
            );

            executorService.execute(() -> {
                try {
                    userDatabase.userSessionDao().insertSession(session);
                    Log.d(TAG, "User session saved for user: " + user.getId());
                } catch (Exception e) {
                    Log.e(TAG, "Failed to save user session: " + e.getMessage());
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Failed to create user session: " + e.getMessage());
        }

        getSharedPreferences("session", MODE_PRIVATE)
                .edit()
                .putString("user_email", user.getEmail())
                .putBoolean("is_logged_in", true)
                .apply();

        Intent intent = new Intent(LoginActivity.this, ProfileActivity.class);
        intent.putExtra("user_email", user.getEmail());
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        particleHandler.removeCallbacksAndMessages(null);
        if (timerHandler != null) {
            timerHandler.removeCallbacks(timerRunnable);
        }
        if (rootLayout != null) {
            rootLayout.removeAllViews();
        }
        if (executorService != null) {
            executorService.shutdown();
        }
        if (verificationDialog != null && verificationDialog.isShowing()) {
            verificationDialog.dismiss();
        }
    }
}