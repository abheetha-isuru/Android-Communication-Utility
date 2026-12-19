package com.example.mobileappdevelopment;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView ivEditProfileImage;
    private TextView tvChangePhoto;
    private EditText etEditFullName, etEditMobile, etEditEmail;
    private RadioGroup rgEditGender;
    private RadioButton rbEditMale, rbEditFemale, rbEditOther;
    private Spinner spinnerEditCountry, spinnerEditCountryCode;
    private Button btnSaveProfile;

    private UserDatabase userDatabase;
    private User currentUser;
    private String userEmail;

    private byte[] currentImageBytes;
    private Bitmap selectedBitmap;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    private String[] countries = {
            "Afghanistan", "Albania", "Algeria", "Argentina", "Australia",
            "Bangladesh", "Brazil", "Canada", "China", "Egypt", "France",
            "Germany", "India", "Indonesia", "Iran", "Iraq", "Italy", "Japan",
            "Malaysia", "Mexico", "Nepal", "Netherlands", "New Zealand",
            "Nigeria", "Pakistan", "Philippines", "Poland", "Russia",
            "Saudi Arabia", "Singapore", "South Africa", "South Korea", "Spain",
            "Sweden", "Switzerland", "Thailand", "Turkey", "UAE", "UK", "USA"
    };

    private String[] countryCodes = {
            "+93", "+355", "+213", "+54", "+61", "+880", "+55", "+1", "+86",
            "+20", "+33", "+49", "+91", "+62", "+98", "+964", "+39", "+81",
            "+60", "+52", "+977", "+31", "+64", "+234", "+92", "+63", "+48",
            "+7", "+966", "+65", "+27", "+82", "+34", "+46", "+41", "+66",
            "+90", "+971", "+44", "+1"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupSpinners();
        setupImagePicker();
        loadUserData();
        setupClickListeners();
    }

    private void initViews() {
        ivEditProfileImage = findViewById(R.id.ivEditProfileImage);
        tvChangePhoto = findViewById(R.id.tvChangePhoto);
        etEditFullName = findViewById(R.id.etEditFullName);
        etEditMobile = findViewById(R.id.etEditMobile);
        etEditEmail = findViewById(R.id.etEditEmail);
        rgEditGender = findViewById(R.id.rgEditGender);
        rbEditMale = findViewById(R.id.rbEditMale);
        rbEditFemale = findViewById(R.id.rbEditFemale);
        rbEditOther = findViewById(R.id.rbEditOther);
        spinnerEditCountry = findViewById(R.id.spinnerEditCountry);
        spinnerEditCountryCode = findViewById(R.id.spinnerEditCountryCode);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        userDatabase = UserDatabase.getInstance(this);
        userEmail = getIntent().getStringExtra("user_email");
    }

    private void setupSpinners() {
        ArrayAdapter<String> countryAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                countries
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getColor(android.R.color.white));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getColor(android.R.color.white));
                textView.setBackgroundColor(getColor(android.R.color.darker_gray));
                return view;
            }
        };
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditCountry.setAdapter(countryAdapter);

        ArrayAdapter<String> codeAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                countryCodes
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getColor(android.R.color.white));
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setTextColor(getColor(android.R.color.white));
                textView.setBackgroundColor(getColor(android.R.color.darker_gray));
                return view;
            }
        };
        codeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditCountryCode.setAdapter(codeAdapter);

        spinnerEditCountry.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                spinnerEditCountryCode.setSelection(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            InputStream inputStream = getContentResolver().openInputStream(imageUri);
                            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
                            selectedBitmap = cropToCircle(originalBitmap);
                            currentImageBytes = convertBitmapToByteArray(selectedBitmap);
                            ivEditProfileImage.setImageBitmap(selectedBitmap);
                            Toast.makeText(EditProfileActivity.this, "Image updated!", Toast.LENGTH_SHORT).show();
                            inputStream.close();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(EditProfileActivity.this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void loadUserData() {
        new Thread(() -> {
            User user = userDatabase.userDao().getUserByEmail(userEmail);
            runOnUiThread(() -> {
                if (user != null) {
                    currentUser = user;
                    displayUserData(user);
                } else {
                    Toast.makeText(EditProfileActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();
    }

    private void displayUserData(User user) {
        etEditFullName.setText(user.getFullName());
        etEditMobile.setText(user.getMobileNumber());
        etEditEmail.setText(user.getEmail());

        String gender = user.getGender();
        if (gender.equalsIgnoreCase("Male")) {
            rbEditMale.setChecked(true);
        } else if (gender.equalsIgnoreCase("Female")) {
            rbEditFemale.setChecked(true);
        } else {
            rbEditOther.setChecked(true);
        }

        String address = user.getAddress();
        if (address != null && address.contains("Country: ")) {
            String country = address.substring(address.lastIndexOf("Country: ") + 9);
            for (int i = 0; i < countries.length; i++) {
                if (countries[i].equalsIgnoreCase(country)) {
                    spinnerEditCountry.setSelection(i);
                    break;
                }
            }
        }

        String countryCode = user.getCountryCode();
        for (int i = 0; i < countryCodes.length; i++) {
            if (countryCodes[i].equals(countryCode)) {
                spinnerEditCountryCode.setSelection(i);
                break;
            }
        }

        byte[] imageBytes = user.getProfileImage();
        if (imageBytes != null && imageBytes.length > 0) {
            Bitmap originalBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
            if (originalBitmap != null) {
                Bitmap circleBitmap = cropToCircle(originalBitmap);
                ivEditProfileImage.setImageBitmap(circleBitmap);
                currentImageBytes = imageBytes;
            }
        }
    }

    private void setupClickListeners() {
        tvChangePhoto.setOnClickListener(v -> openImagePicker());
        ivEditProfileImage.setOnClickListener(v -> openImagePicker());

        btnSaveProfile.setOnClickListener(v -> {
            if (validateForm()) {
                showPasswordDialog();
            }
        });
    }

    private void openImagePicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        100);
                return;
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        100);
                return;
            }
        }

        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    // ==================== FIXED VALIDATE FORM ====================
    private boolean validateForm() {
        String fullName = etEditFullName.getText().toString().trim();
        if (fullName.isEmpty()) {
            etEditFullName.setError("Full name required");
            etEditFullName.requestFocus();
            return false;
        } else if (fullName.length() < 3) {
            etEditFullName.setError("Minimum 3 characters");
            etEditFullName.requestFocus();
            return false;
        } else if (!fullName.matches("[a-zA-Z\\s]+")) {
            etEditFullName.setError("Only letters and spaces");
            etEditFullName.requestFocus();
            return false;
        }

        String mobile = etEditMobile.getText().toString().trim();
        if (mobile.isEmpty()) {
            etEditMobile.setError("Mobile number required");
            etEditMobile.requestFocus();
            return false;
        } else if (mobile.length() < 7) {
            etEditMobile.setError("Minimum 7 digits");
            etEditMobile.requestFocus();
            return false;
        }

        String email = etEditEmail.getText().toString().trim();
        if (email.isEmpty()) {
            etEditEmail.setError("Email required");
            etEditEmail.requestFocus();
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEditEmail.setError("Invalid email");
            etEditEmail.requestFocus();
            return false;
        }

        if (rgEditGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void showPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_password_verify, null);
        EditText etPassword = dialogView.findViewById(R.id.etVerifyPassword);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnConfirm = dialogView.findViewById(R.id.btnConfirm);
        TextView tvError = dialogView.findViewById(R.id.tvPasswordError);

        AlertDialog dialog = builder.setView(dialogView)
                .setCancelable(false)
                .create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String enteredPassword = etPassword.getText().toString().trim();
            if (enteredPassword.isEmpty()) {
                tvError.setText("Please enter your password");
                tvError.setVisibility(View.VISIBLE);
                return;
            }

            boolean isValid = PasswordHelper.verifyPassword(
                    enteredPassword,
                    currentUser.getPasswordHash(),
                    currentUser.getPasswordSalt()
            );

            if (isValid) {
                dialog.dismiss();
                saveProfileData();
            } else {
                tvError.setText("Incorrect password");
                tvError.setVisibility(View.VISIBLE);
                etPassword.setText("");
            }
        });

        dialog.show();
    }

    // ==================== FIXED SAVE PROFILE DATA ====================
    private void saveProfileData() {
        String fullName = etEditFullName.getText().toString().trim();
        String mobile = etEditMobile.getText().toString().trim();
        String email = etEditEmail.getText().toString().trim();

        String gender = "Other";
        if (rbEditMale.isChecked()) {
            gender = "Male";
        } else if (rbEditFemale.isChecked()) {
            gender = "Female";
        }

        String country = spinnerEditCountry.getSelectedItem().toString();
        String countryCode = spinnerEditCountryCode.getSelectedItem().toString();
        String address = currentUser.getAddress();
        if (address != null) {
            if (address.contains("Country: ")) {
                address = address.substring(0, address.lastIndexOf("Country: ")) + "Country: " + country;
            } else {
                address = address + "\nCountry: " + country;
            }
        } else {
            address = "Country: " + country;
        }

        currentUser.setFullName(fullName);
        currentUser.setMobileNumber(mobile);
        currentUser.setEmail(email);
        currentUser.setGender(gender);
        currentUser.setAddress(address);
        currentUser.setCountryCode(countryCode);

        if (currentImageBytes != null) {
            currentUser.setProfileImage(currentImageBytes);
        }

        // ✅ Safety check: ensure required fields are not null
        if (TextUtils.isEmpty(currentUser.getUsername())) {
            Toast.makeText(this, "Username missing. Please re-login.", Toast.LENGTH_LONG).show();
            return;
        }
        if (TextUtils.isEmpty(currentUser.getPasswordHash()) || TextUtils.isEmpty(currentUser.getPasswordSalt())) {
            Toast.makeText(this, "Account data corrupted. Please contact support.", Toast.LENGTH_LONG).show();
            return;
        }

        new Thread(() -> {
            try {
                userDatabase.userDao().updateUser(currentUser);
                runOnUiThread(() -> {
                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(EditProfileActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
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

    private byte[] convertBitmapToByteArray(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return baos.toByteArray();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission required to select image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}