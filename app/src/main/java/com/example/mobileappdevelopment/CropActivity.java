package com.example.mobileappdevelopment;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Rect;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.io.FileOutputStream;

public class CropActivity extends AppCompatActivity {

    private CropImageView cropImageView;
    private Button btnCropApply, btnCropCancel, btnCropReset;

    private Bitmap originalBitmap;
    private String imagePath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crop);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        cropImageView = findViewById(R.id.cropImageView);
        btnCropApply = findViewById(R.id.btnCropApply);
        btnCropCancel = findViewById(R.id.btnCropCancel);
        btnCropReset = findViewById(R.id.btnCropReset);

        imagePath = getIntent().getStringExtra("image_path");

        if (imagePath != null) {
            File file = new File(imagePath);
            if (file.exists()) {
                // Load full resolution without sampling
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                originalBitmap = BitmapFactory.decodeFile(imagePath, options);
                if (originalBitmap != null) {
                    cropImageView.setBitmap(originalBitmap);
                } else {
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                Toast.makeText(this, "Image file not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "No image provided", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnCropApply.setOnClickListener(v -> applyCrop());
        btnCropCancel.setOnClickListener(v -> finish());
        btnCropReset.setOnClickListener(v -> cropImageView.resetCrop());
    }

    private void applyCrop() {
        Rect cropRect = cropImageView.getCropRect();
        if (cropRect == null || originalBitmap == null) {
            Toast.makeText(this, "No crop area selected", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int left = cropRect.left;
            int top = cropRect.top;
            int right = cropRect.right;
            int bottom = cropRect.bottom;

            // Clamp to image bounds
            left = Math.max(0, Math.min(left, originalBitmap.getWidth()));
            top = Math.max(0, Math.min(top, originalBitmap.getHeight()));
            right = Math.max(0, Math.min(right, originalBitmap.getWidth()));
            bottom = Math.max(0, Math.min(bottom, originalBitmap.getHeight()));

            // Ensure valid crop area
            if (right - left < 5 || bottom - top < 5) {
                Toast.makeText(this, "Crop area too small", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crop the exact selected area
            Bitmap croppedBitmap = Bitmap.createBitmap(
                    originalBitmap,
                    left,
                    top,
                    right - left,
                    bottom - top
            );

            // Save cropped image
            File cacheDir = getCacheDir();
            File outputFile = new File(cacheDir, "cropped_image_" + System.currentTimeMillis() + ".jpg");
            FileOutputStream fos = new FileOutputStream(outputFile);
            croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 95, fos);
            fos.close();

            // Clean up
            if (croppedBitmap != null && !croppedBitmap.isRecycled()) {
                croppedBitmap.recycle();
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("cropped_image_path", outputFile.getAbsolutePath());
            setResult(RESULT_OK, resultIntent);
            finish();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to crop image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (originalBitmap != null && !originalBitmap.isRecycled()) {
            originalBitmap.recycle();
        }
    }
}