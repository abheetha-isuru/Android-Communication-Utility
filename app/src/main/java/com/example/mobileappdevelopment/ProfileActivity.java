package com.example.mobileappdevelopment;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private ImageView ivProfileImage;
    private TextView tvProfileFullName, tvProfileUsername, tvProfileFullNameDetail;
    private TextView tvProfileDob, tvProfileGender, tvProfileEmail, tvProfileMobile;
    private TextView tvProfileAddress, tvProfileCountry, tvProfileZipCode;
    private UserDatabase userDatabase;
    private User currentUser;
    private String userEmail;

    private FrameLayout floatBubbleContainer;
    private ImageView floatChatBubble;
    private TextView tvUnreadCount;
    private GestureDetector gestureDetector;

    private int unreadCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        userEmail = getIntent().getStringExtra("user_email");
        if (userEmail == null || userEmail.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
            userEmail = prefs.getString("user_email", null);
            if (userEmail == null || userEmail.isEmpty()) {
                Toast.makeText(this, "Error: No email provided", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        try {
            userDatabase = UserDatabase.getInstance(this);
            if (userDatabase == null) {
                Toast.makeText(this, "Database initialization failed", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUserData();
        initFloatingBubble();
        checkUnreadMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userEmail != null && !userEmail.isEmpty()) {
            loadUserData();
        }
        checkUnreadMessages();
        restoreBubblePosition();
    }

    private void loadUserData() {
        new Thread(() -> {
            try {
                User user = userDatabase.userDao().getUserByEmail(userEmail);
                runOnUiThread(() -> {
                    if (user != null) {
                        currentUser = user;
                        setupUI();
                        setupDrawer();
                    } else {
                        Toast.makeText(ProfileActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(ProfileActivity.this, "Error loading user: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        }).start();
    }

    private void setupUI() {
        ivProfileImage = findViewById(R.id.ivProfileImage);
        tvProfileFullName = findViewById(R.id.tvProfileFullName);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfileFullNameDetail = findViewById(R.id.tvProfileFullNameDetail);
        tvProfileDob = findViewById(R.id.tvProfileDob);
        tvProfileGender = findViewById(R.id.tvProfileGender);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileMobile = findViewById(R.id.tvProfileMobile);
        tvProfileAddress = findViewById(R.id.tvProfileAddress);
        tvProfileCountry = findViewById(R.id.tvProfileCountry);
        tvProfileZipCode = findViewById(R.id.tvProfileZipCode);

        tvProfileFullName.setText(currentUser.getFullName());
        tvProfileUsername.setText("@" + currentUser.getUsername());
        tvProfileFullNameDetail.setText(currentUser.getFullName());
        tvProfileDob.setText(currentUser.getDob());
        tvProfileGender.setText(currentUser.getGender());
        tvProfileEmail.setText(currentUser.getEmail());
        tvProfileMobile.setText(currentUser.getMobileNumber());

        String countryCode = currentUser.getCountryCode();
        if (countryCode != null && !countryCode.isEmpty() && !countryCode.equals("Not selected")) {
            tvProfileCountry.setText("Country Code: " + countryCode);
        } else {
            tvProfileCountry.setText("Country Code: Not set");
        }

        tvProfileAddress.setText(currentUser.getAddress());
        tvProfileZipCode.setText(currentUser.getZipCode());

        byte[] imageBytes = currentUser.getProfileImage();
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            if (originalBitmap != null) {
                Bitmap circleBitmap = cropToCircle(originalBitmap);
                ivProfileImage.setImageBitmap(circleBitmap);
            }
        }
    }

    // ==================== FLOATING CHAT BUBBLE - FIXED ====================
    private void initFloatingBubble() {
        floatBubbleContainer = findViewById(R.id.floatBubbleContainer);
        floatChatBubble = findViewById(R.id.floatChatBubble);
        tvUnreadCount = findViewById(R.id.tvUnreadCount);

        if (floatBubbleContainer != null) {
            floatBubbleContainer.setVisibility(View.VISIBLE);
            floatBubbleContainer.bringToFront();
        }
        if (floatChatBubble != null) {
            floatChatBubble.setVisibility(View.VISIBLE);
        }

        // Initialize GestureDetector
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                openLiveChat();
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent e1, MotionEvent e2, float distanceX, float distanceY) {
                // Move the bubble
                float newX = floatBubbleContainer.getX() - distanceX;
                float newY = floatBubbleContainer.getY() - distanceY;

                // Keep within screen bounds
                int screenWidth = getWindowManager().getDefaultDisplay().getWidth();
                int screenHeight = getWindowManager().getDefaultDisplay().getHeight();
                int bubbleWidth = floatBubbleContainer.getWidth();
                int bubbleHeight = floatBubbleContainer.getHeight();

                newX = Math.max(0, Math.min(newX, screenWidth - bubbleWidth));
                newY = Math.max(0, Math.min(newY, screenHeight - bubbleHeight - 100));

                floatBubbleContainer.setX(newX);
                floatBubbleContainer.setY(newY);
                return true;
            }
        });

        // Attach touch listener
        floatBubbleContainer.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureDetector.onTouchEvent(event);
            }
        });

        // Fallback click listener (should not be needed, but safe)
        floatBubbleContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLiveChat();
            }
        });
    }

    private void openLiveChat() {
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(ProfileActivity.this, SupportChatActivity.class);
        intent.putExtra("user_email", currentUser.getEmail());
        startActivity(intent);
    }

    private void saveBubblePosition() {
        try {
            SharedPreferences prefs = getSharedPreferences("chat_bubble", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putFloat("bubble_x", floatBubbleContainer.getX());
            editor.putFloat("bubble_y", floatBubbleContainer.getY());
            editor.apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void restoreBubblePosition() {
        try {
            SharedPreferences prefs = getSharedPreferences("chat_bubble", MODE_PRIVATE);
            float x = prefs.getFloat("bubble_x", -1);
            float y = prefs.getFloat("bubble_y", -1);
            if (x != -1 && y != -1 && floatBubbleContainer != null) {
                floatBubbleContainer.setX(x);
                floatBubbleContainer.setY(y);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void checkUnreadMessages() {
        if (userDatabase == null || currentUser == null) return;

        new Thread(() -> {
            try {
                List<ChatMessage> unread = userDatabase.chatMessageDao()
                        .getUnreadBotMessages(currentUser.getId(), "support");
                runOnUiThread(() -> {
                    unreadCount = (unread != null) ? unread.size() : 0;
                    if (unreadCount > 0 && tvUnreadCount != null) {
                        tvUnreadCount.setVisibility(View.VISIBLE);
                        tvUnreadCount.setText(String.valueOf(unreadCount));
                    } else if (tvUnreadCount != null) {
                        tvUnreadCount.setVisibility(View.GONE);
                    }
                });
            } catch (Exception e) {
                Log.e("Profile", "Failed to check unread: " + e.getMessage());
            }
        }).start();
    }

    private void setupDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeButtonEnabled(true);
        }

        drawerLayout = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        toolbar.setNavigationIcon(R.drawable.ic_menu_white);

        NavigationView navigationView = findViewById(R.id.navView);
        navigationView.setNavigationItemSelectedListener(this);

        navigationView.setItemTextColor(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        navigationView.setItemIconTintList(android.content.res.ColorStateList.valueOf(0xFFFFFFFF));

        MenuItem logoutItem = navigationView.getMenu().findItem(R.id.nav_logout);
        if (logoutItem != null) {
            android.graphics.drawable.Drawable icon = ContextCompat.getDrawable(this, R.drawable.ic_logout_red);
            if (icon != null) {
                icon.setTint(Color.RED);
                logoutItem.setIcon(icon);
            }
        }

        View headerView = navigationView.getHeaderView(0);
        ImageView navHeaderImage = headerView.findViewById(R.id.navHeaderImage);
        TextView navHeaderUsername = headerView.findViewById(R.id.navHeaderUsername);
        TextView navHeaderEmail = headerView.findViewById(R.id.navHeaderEmail);

        navHeaderUsername.setText(currentUser.getUsername());
        navHeaderEmail.setText(currentUser.getEmail());

        byte[] imageBytes = currentUser.getProfileImage();
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            if (originalBitmap != null) {
                Bitmap circleBitmap = cropToCircle(originalBitmap);
                navHeaderImage.setImageBitmap(circleBitmap);
            }
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_edit_profile) {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            intent.putExtra("user_email", currentUser.getEmail());
            startActivity(intent);
        } else if (id == R.id.nav_image_editor) {
            startActivity(new Intent(this, ImageEditorActivity.class));
        } else if (id == R.id.nav_camera) {
            startActivity(new Intent(this, CameraActivity.class));
        } else if (id == R.id.nav_call) {
            Intent intent = new Intent(ProfileActivity.this, CallActivity.class);
            intent.putExtra("user_email", currentUser.getEmail());
            startActivity(intent);
        } else if (id == R.id.nav_email) {
            startActivity(new Intent(this, EmailActivity.class));
        } else if (id == R.id.nav_recorder) {
            startActivity(new Intent(this, VoiceRecorderActivity.class));
        } else if (id == R.id.nav_notification) {
            sendNotification();
        } else if (id == R.id.nav_bluetooth) {
            startActivity(new Intent(this, BluetoothActivity.class));
        } else if (id == R.id.nav_maps) {
            startActivity(new Intent(this, MapOSMActivity.class));
        } else if (id == R.id.nav_sms) {
            startActivity(new Intent(this, SmsActivity.class));
        } else if (id == R.id.nav_ringtone) {
            startActivity(new Intent(this, RingtoneActivity.class));
        } else if (id == R.id.nav_ai_chat) {
            startActivity(new Intent(this, AIChatActivity.class));
        } else if (id == R.id.nav_support_chat) {
            startActivity(new Intent(this, SupportChatActivity.class));
        } else if (id == R.id.nav_logout) {
            if (currentUser != null && userDatabase != null) {
                new Thread(() -> {
                    try {
                        String logoutTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                .format(new Date());
                        userDatabase.userSessionDao().endActiveSession(currentUser.getId(), logoutTime);
                        Log.d("ProfileActivity", "User session ended for user: " + currentUser.getId());
                    } catch (Exception e) {
                        Log.e("ProfileActivity", "Failed to end session: " + e.getMessage());
                    }
                }).start();
            }

            getSharedPreferences("session", MODE_PRIVATE).edit().clear().apply();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void sendNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "profile_channel",
                    "Profile Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications from profile");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "profile_channel")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Hello " + currentUser.getUsername() + "!")
                .setContentText("Welcome to your profile! Enjoy the features.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        manager.notify(2, builder.build());

        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(500);
            }
        }
    }

    private Bitmap cropToCircle(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        int x = (bitmap.getWidth() - size) / 2;
        int y = (bitmap.getHeight() - size) / 2;
        Bitmap squaredBitmap = Bitmap.createBitmap(bitmap, x, y, size, size);

        Bitmap circleBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(circleBitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        BitmapShader shader = new BitmapShader(squaredBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        paint.setShader(shader);
        canvas.drawCircle(size / 2, size / 2, size / 2, paint);
        return circleBitmap;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        saveBubblePosition();
    }
}