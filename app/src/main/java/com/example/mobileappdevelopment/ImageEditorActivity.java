package com.example.mobileappdevelopment;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageEditorActivity extends AppCompatActivity {

    private ImageView ivEditorImage;
    private Button btnSave;
    private Button btnSelectImage, btnReset, btnCrop;
    private Button btnGray, btnRed, btnGreen, btnBlue;
    private SeekBar sbBrightness, sbContrast, sbSaturation;
    private TextView tvBrightnessValue, tvContrastValue, tvSaturationValue;
    private LinearLayout slidersContainer;
    private ProgressBar progressBar;

    private Bitmap originalBitmap;
    private Bitmap workingBitmap;
    private Bitmap displayBitmap;

    private String currentFilter = "";
    private boolean isProcessing = false;
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<Intent> cropLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_editor);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupGalleryPicker();
        setupCameraLauncher();
        setupCropLauncher();
        setupClickListeners();
        setupSliders();
    }

    private void initViews() {
        ivEditorImage = findViewById(R.id.ivEditorImage);
        btnSave = findViewById(R.id.btnSave);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        btnReset = findViewById(R.id.btnReset);
        btnCrop = findViewById(R.id.btnCrop);
        btnGray = findViewById(R.id.btnGray);
        btnRed = findViewById(R.id.btnRed);
        btnGreen = findViewById(R.id.btnGreen);
        btnBlue = findViewById(R.id.btnBlue);
        sbBrightness = findViewById(R.id.sbBrightness);
        sbContrast = findViewById(R.id.sbContrast);
        sbSaturation = findViewById(R.id.sbSaturation);
        tvBrightnessValue = findViewById(R.id.tvBrightnessValue);
        tvContrastValue = findViewById(R.id.tvContrastValue);
        tvSaturationValue = findViewById(R.id.tvSaturationValue);
        slidersContainer = findViewById(R.id.slidersContainer);
        progressBar = findViewById(R.id.progressBar);

        ivEditorImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
    }

    private void setupGalleryPicker() {
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            loadImageFromUri(imageUri);
                        }
                    }
                }
        );
    }

    private void setupCameraLauncher() {
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String imagePath = result.getData().getStringExtra("image_path");
                        if (imagePath != null) {
                            File file = new File(imagePath);
                            if (file.exists()) {
                                BitmapFactory.Options options = new BitmapFactory.Options();
                                options.inSampleSize = 2;
                                options.inPreferredConfig = Bitmap.Config.RGB_565;
                                Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);
                                if (bitmap != null) {
                                    loadBitmap(bitmap);
                                    return;
                                }
                            }
                        }
                        getLatestImageFromGallery();
                    }
                }
        );
    }

    private void setupCropLauncher() {
        cropLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String imagePath = result.getData().getStringExtra("cropped_image_path");
                        if (imagePath != null) {
                            File file = new File(imagePath);
                            if (file.exists()) {
                                BitmapFactory.Options options = new BitmapFactory.Options();
                                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                                Bitmap croppedBitmap = BitmapFactory.decodeFile(imagePath, options);
                                if (croppedBitmap != null) {
                                    originalBitmap = croppedBitmap;
                                    workingBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);
                                    displayBitmap = originalBitmap;
                                    ivEditorImage.setImageBitmap(originalBitmap);
                                    resetSliders();
                                    slidersContainer.setVisibility(View.GONE);
                                    currentFilter = "";
                                    Toast.makeText(this, "Crop applied!", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
                }
        );
    }

    private void loadImageFromUri(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            int orientation = getOrientation(imageUri);

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 2;
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            Bitmap tempBitmap = BitmapFactory.decodeStream(inputStream, null, options);
            inputStream.close();

            originalBitmap = rotateBitmap(tempBitmap, orientation);
            loadBitmap(originalBitmap);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBitmap(Bitmap bitmap) {
        if (bitmap != null) {
            originalBitmap = bitmap;
            workingBitmap = originalBitmap.copy(originalBitmap.getConfig(), true);
            displayBitmap = originalBitmap;
            ivEditorImage.setImageBitmap(originalBitmap);
            resetSliders();
            slidersContainer.setVisibility(View.GONE);
            currentFilter = "";
            Toast.makeText(ImageEditorActivity.this, "Image loaded!", Toast.LENGTH_SHORT).show();
        }
    }

    private void getLatestImageFromGallery() {
        String[] projection = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATA
        };

        Cursor cursor = getContentResolver().query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                MediaStore.Images.Media.DATE_ADDED + " DESC LIMIT 1"
        );

        if (cursor != null && cursor.moveToFirst()) {
            int dataColumn = cursor.getColumnIndex(MediaStore.Images.Media.DATA);
            String imagePath = cursor.getString(dataColumn);
            cursor.close();

            if (imagePath != null) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2;
                options.inPreferredConfig = Bitmap.Config.RGB_565;
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath, options);
                if (bitmap != null) {
                    loadBitmap(bitmap);
                    return;
                }
            }
        }
        Toast.makeText(this, "No image found from camera", Toast.LENGTH_SHORT).show();
    }

    private int getOrientation(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            ExifInterface exif = new ExifInterface(inputStream);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            inputStream.close();

            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private Bitmap rotateBitmap(Bitmap bitmap, int degrees) {
        if (degrees == 0 || bitmap == null) return bitmap;
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    private void setupClickListeners() {
        btnSelectImage.setOnClickListener(v -> showImageSourceDialog());

        btnSave.setOnClickListener(v -> saveImage());

        btnReset.setOnClickListener(v -> {
            if (originalBitmap != null) {
                loadBitmap(originalBitmap.copy(originalBitmap.getConfig(), true));
                Toast.makeText(this, "Image reset", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No image to reset", Toast.LENGTH_SHORT).show();
            }
        });

        btnCrop.setOnClickListener(v -> {
            if (originalBitmap != null) {
                try {
                    File cacheDir = getCacheDir();
                    File tempFile = new File(cacheDir, "crop_image_" + System.currentTimeMillis() + ".jpg");
                    FileOutputStream fos = new FileOutputStream(tempFile);
                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
                    fos.close();

                    Intent intent = new Intent(ImageEditorActivity.this, CropActivity.class);
                    intent.putExtra("image_path", tempFile.getAbsolutePath());
                    cropLauncher.launch(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to prepare image for crop", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
            }
        });

        btnGray.setOnClickListener(v -> {
            if (originalBitmap != null && !isProcessing) {
                currentFilter = "gray";
                applyFilterFast();
            } else if (originalBitmap == null) {
                Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
            }
        });

        btnRed.setOnClickListener(v -> {
            if (originalBitmap != null && !isProcessing) {
                currentFilter = "red";
                applyFilterFast();
            } else if (originalBitmap == null) {
                Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
            }
        });

        btnGreen.setOnClickListener(v -> {
            if (originalBitmap != null && !isProcessing) {
                currentFilter = "green";
                applyFilterFast();
            } else if (originalBitmap == null) {
                Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
            }
        });

        btnBlue.setOnClickListener(v -> {
            if (originalBitmap != null && !isProcessing) {
                currentFilter = "blue";
                applyFilterFast();
            } else if (originalBitmap == null) {
                Toast.makeText(this, "Select an image first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showImageSourceDialog() {
        String[] options = {"Gallery", "Camera"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image Source");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openGallery();
            } else {
                openCamera();
            }
        });
        builder.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    101);
            return;
        }

        Intent intent = new Intent(ImageEditorActivity.this, CameraActivity.class);
        cameraLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupSliders() {
        sbBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvBrightnessValue.setText(String.valueOf(progress - 100));
                if (fromUser) {
                    applyFiltersFast();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        sbContrast.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvContrastValue.setText(String.valueOf(progress - 100));
                if (fromUser) {
                    applyFiltersFast();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        sbSaturation.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvSaturationValue.setText(String.valueOf(progress - 100));
                if (fromUser) {
                    applyFiltersFast();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void applyFilterFast() {
        if (isProcessing || originalBitmap == null) return;
        isProcessing = true;
        progressBar.setVisibility(View.VISIBLE);

        new Thread(() -> {
            Bitmap result = null;

            try {
                int maxDimension = 800;
                Bitmap scaledBitmap = originalBitmap;
                if (originalBitmap.getWidth() > maxDimension || originalBitmap.getHeight() > maxDimension) {
                    float scale = Math.min(
                            (float) maxDimension / originalBitmap.getWidth(),
                            (float) maxDimension / originalBitmap.getHeight()
                    );
                    int newWidth = (int) (originalBitmap.getWidth() * scale);
                    int newHeight = (int) (originalBitmap.getHeight() * scale);
                    scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, newWidth, newHeight, true);
                }

                if (currentFilter.equals("gray")) {
                    result = applyGrayScaleFast(scaledBitmap);
                } else if (currentFilter.equals("red")) {
                    result = applyColorTintFast(scaledBitmap, 1, 0, 0);
                } else if (currentFilter.equals("green")) {
                    result = applyColorTintFast(scaledBitmap, 0, 1, 0);
                } else if (currentFilter.equals("blue")) {
                    result = applyColorTintFast(scaledBitmap, 0, 0, 1);
                }

                if (result != null && result.getWidth() != originalBitmap.getWidth()) {
                    Bitmap scaledResult = Bitmap.createScaledBitmap(result, originalBitmap.getWidth(), originalBitmap.getHeight(), true);
                    result.recycle();
                    result = scaledResult;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            final Bitmap finalResult = result;
            mainHandler.post(() -> {
                isProcessing = false;
                progressBar.setVisibility(View.GONE);

                if (finalResult != null) {
                    workingBitmap = finalResult;
                    displayBitmap = workingBitmap;
                    ivEditorImage.setImageBitmap(workingBitmap);
                    slidersContainer.setVisibility(View.VISIBLE);
                    Toast.makeText(ImageEditorActivity.this, "Filter applied", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ImageEditorActivity.this, "Failed to apply filter", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void applyFiltersFast() {
        if (isProcessing || originalBitmap == null) return;
        isProcessing = true;

        new Thread(() -> {
            Bitmap result = null;

            try {
                Bitmap sourceBitmap = (displayBitmap != null) ? displayBitmap : originalBitmap;

                int brightness = sbBrightness.getProgress() - 100;
                float contrast = 1 + (sbContrast.getProgress() - 100) / 100.0f;
                float saturation = 1 + (sbSaturation.getProgress() - 100) / 100.0f;

                int maxDimension = 800;
                Bitmap scaledBitmap = sourceBitmap;
                boolean wasScaled = false;
                if (sourceBitmap.getWidth() > maxDimension || sourceBitmap.getHeight() > maxDimension) {
                    float scale = Math.min(
                            (float) maxDimension / sourceBitmap.getWidth(),
                            (float) maxDimension / sourceBitmap.getHeight()
                    );
                    int newWidth = (int) (sourceBitmap.getWidth() * scale);
                    int newHeight = (int) (sourceBitmap.getHeight() * scale);
                    scaledBitmap = Bitmap.createScaledBitmap(sourceBitmap, newWidth, newHeight, true);
                    wasScaled = true;
                }

                result = applyFiltersSyncFast(scaledBitmap, brightness, contrast, saturation);

                if (wasScaled && result != null) {
                    Bitmap scaledResult = Bitmap.createScaledBitmap(result, sourceBitmap.getWidth(), sourceBitmap.getHeight(), true);
                    result.recycle();
                    result = scaledResult;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            final Bitmap finalResult = result;
            mainHandler.post(() -> {
                isProcessing = false;
                if (finalResult != null) {
                    workingBitmap = finalResult;
                    displayBitmap = workingBitmap;
                    ivEditorImage.setImageBitmap(workingBitmap);
                }
            });
        }).start();
    }

    private Bitmap applyFiltersSyncFast(Bitmap bitmap, int brightness, float contrast, float saturation) {
        if (bitmap == null) return null;

        Bitmap result = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.RGB_565);

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = Color.red(p);
            int g = Color.green(p);
            int b = Color.blue(p);
            int a = Color.alpha(p);

            r = Math.min(255, Math.max(0, r + brightness));
            g = Math.min(255, Math.max(0, g + brightness));
            b = Math.min(255, Math.max(0, b + brightness));

            r = (int) (((r - 128) * contrast) + 128);
            g = (int) (((g - 128) * contrast) + 128);
            b = (int) (((b - 128) * contrast) + 128);
            r = Math.min(255, Math.max(0, r));
            g = Math.min(255, Math.max(0, g));
            b = Math.min(255, Math.max(0, b));

            float gray = 0.33f * r + 0.59f * g + 0.11f * b;
            r = (int) (gray + saturation * (r - gray));
            g = (int) (gray + saturation * (g - gray));
            b = (int) (gray + saturation * (b - gray));
            r = Math.min(255, Math.max(0, r));
            g = Math.min(255, Math.max(0, g));
            b = Math.min(255, Math.max(0, b));

            pixels[i] = Color.argb(a, r, g, b);
        }

        result.setPixels(pixels, 0, width, 0, 0, width, height);
        return result;
    }

    private Bitmap applyGrayScaleFast(Bitmap bitmap) {
        if (bitmap == null) return null;

        Bitmap result = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.RGB_565);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = Color.red(p);
            int g = Color.green(p);
            int b = Color.blue(p);
            int gray = (int) (0.33 * r + 0.59 * g + 0.11 * b);
            pixels[i] = Color.argb(Color.alpha(p), gray, gray, gray);
        }

        result.setPixels(pixels, 0, width, 0, 0, width, height);
        return result;
    }

    private Bitmap applyColorTintFast(Bitmap bitmap, int redFactor, int greenFactor, int blueFactor) {
        if (bitmap == null) return null;

        Bitmap result = Bitmap.createBitmap(bitmap.getWidth(), bitmap.getHeight(), Bitmap.Config.RGB_565);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
        int tintValue = 150;

        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = Math.min(255, Color.red(p) + redFactor * tintValue);
            int g = Math.min(255, Color.green(p) + greenFactor * tintValue);
            int b = Math.min(255, Color.blue(p) + blueFactor * tintValue);
            pixels[i] = Color.argb(Color.alpha(p), r, g, b);
        }

        result.setPixels(pixels, 0, width, 0, 0, width, height);
        return result;
    }

    private void resetSliders() {
        sbBrightness.setProgress(100);
        sbContrast.setProgress(100);
        sbSaturation.setProgress(100);
        tvBrightnessValue.setText("0");
        tvContrastValue.setText("0");
        tvSaturationValue.setText("0");
        slidersContainer.setVisibility(View.GONE);
    }

    private void saveImage() {
        if (displayBitmap == null) {
            Toast.makeText(this, "No image to save", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "EditedImage_" + timeStamp + ".jpg";

            ContentValues contentValues = new ContentValues();
            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/EditedImages");
            }

            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);

            if (uri != null) {
                FileOutputStream outputStream = (FileOutputStream) getContentResolver().openOutputStream(uri);
                displayBitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream);
                outputStream.close();
                Toast.makeText(this, "Image saved to gallery!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (originalBitmap != null && !originalBitmap.isRecycled()) {
            originalBitmap.recycle();
        }
        if (workingBitmap != null && !workingBitmap.isRecycled() && workingBitmap != originalBitmap) {
            workingBitmap.recycle();
        }
        if (displayBitmap != null && !displayBitmap.isRecycled() && displayBitmap != originalBitmap && displayBitmap != workingBitmap) {
            displayBitmap.recycle();
        }
    }
}