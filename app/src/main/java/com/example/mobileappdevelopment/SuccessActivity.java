package com.example.mobileappdevelopment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SuccessActivity extends AppCompatActivity {

    private ImageView ivSuccessImage;
    private TextView tvSuccessName, tvSuccessEmail, tvSuccessEmailDetail, tvSuccessMobile;
    private Button btnDone;
    private UserDatabase userDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_success);

        ivSuccessImage = findViewById(R.id.ivSuccessImage);
        tvSuccessName = findViewById(R.id.tvSuccessName);
        tvSuccessEmail = findViewById(R.id.tvSuccessEmail);
        tvSuccessEmailDetail = findViewById(R.id.tvSuccessEmailDetail);
        tvSuccessMobile = findViewById(R.id.tvSuccessMobile);
        btnDone = findViewById(R.id.btnDone);

        userDatabase = UserDatabase.getInstance(this);

        String email = getIntent().getStringExtra("user_email");
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "Error: No email provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Fetch user from database
        new Thread(() -> {
            User user = userDatabase.userDao().getUserByEmail(email);
            runOnUiThread(() -> {
                if (user != null) {
                    displayUserData(user);
                } else {
                    Toast.makeText(SuccessActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();

        // Redirect to Login page instead of staying on registration page
        btnDone.setOnClickListener(v -> {
            Intent intent = new Intent(SuccessActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void displayUserData(User user) {
        tvSuccessName.setText(user.getFullName());
        tvSuccessEmail.setText(user.getEmail());
        tvSuccessEmailDetail.setText(user.getEmail());
        tvSuccessMobile.setText(user.getMobileNumber());

        byte[] imageBytes = user.getProfileImage();
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            if (originalBitmap != null) {
                Bitmap circleBitmap = cropToCircle(originalBitmap);
                ivSuccessImage.setImageBitmap(circleBitmap);
            } else {
                ivSuccessImage.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            ivSuccessImage.setImageResource(R.drawable.ic_launcher_foreground);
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
}