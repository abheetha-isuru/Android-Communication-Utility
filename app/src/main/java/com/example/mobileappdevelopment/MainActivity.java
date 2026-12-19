package com.example.mobileappdevelopment;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private ImageView imageProfile;
    private TextView tvUploadPhoto;
    private LinearLayout btnUploadImage;
    private Button btnSignUp, btnLogin;
    private EditText editUsername, editFullName, editMobileNumber;
    private EditText editEmail, editAddress, editZipCode, editPassword, editConfirmPassword;
    private TextView tvDob;
    private RadioGroup radioGroupGender;
    private Spinner spinnerCountry, spinnerCountryCode;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private byte[] currentImageBytes;
    private Bitmap selectedBitmap;

    private List<Country> countries = new ArrayList<>();
    private UserDatabase userDatabase;

    private Map<String, int[]> phoneLengthMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            userDatabase = UserDatabase.getInstance(this);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        initViews();
        setupCountrySpinners();
        setupImagePicker();
        setupCameraLauncher();
        setupClickListeners();
        addTextWatchers();
        setupMobileNumberFilter();
        setupPhoneLengthMap();
    }

    private void initViews() {
        imageProfile = findViewById(R.id.imageProfile);
        tvUploadPhoto = findViewById(R.id.tvUploadPhoto);
        btnUploadImage = findViewById(R.id.btnUploadImage);
        btnSignUp = findViewById(R.id.btnSignUp);
        btnLogin = findViewById(R.id.btnLogin);

        editUsername = findViewById(R.id.editUsername);
        editFullName = findViewById(R.id.editFullName);
        tvDob = findViewById(R.id.tvDob);
        editMobileNumber = findViewById(R.id.editMobileNumber);
        editEmail = findViewById(R.id.editEmail);
        editAddress = findViewById(R.id.editAddress);
        editZipCode = findViewById(R.id.editZipCode);
        editPassword = findViewById(R.id.editPassword);
        editConfirmPassword = findViewById(R.id.editConfirmPassword);

        radioGroupGender = findViewById(R.id.radioGroupGender);
        spinnerCountry = findViewById(R.id.spinnerCountry);
        spinnerCountryCode = findViewById(R.id.spinnerCountryCode);
    }

    private void setupCountrySpinners() {
        loadCountries();

        ArrayAdapter<Country> countryAdapter = new ArrayAdapter<Country>(
                this,
                android.R.layout.simple_spinner_item,
                countries
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                Country country = getItem(position);
                textView.setText(country.getFlag() + " " + country.getName());
                textView.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                Country country = getItem(position);
                textView.setText(country.getFlag() + " " + country.getName());
                textView.setTextColor(Color.WHITE);
                textView.setBackgroundColor(Color.parseColor("#1E293B"));
                return view;
            }
        };
        countryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCountry.setAdapter(countryAdapter);

        List<String> countryCodes = new ArrayList<>();
        for (Country country : countries) {
            countryCodes.add(country.getCode());
        }

        ArrayAdapter<String> codeAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                countryCodes
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setText(countries.get(position).getFlag() + " " + countries.get(position).getCode());
                textView.setTextColor(Color.WHITE);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                TextView textView = (TextView) view;
                textView.setText(countries.get(position).getFlag() + " " + countries.get(position).getCode());
                textView.setTextColor(Color.WHITE);
                textView.setBackgroundColor(Color.parseColor("#1E293B"));
                return view;
            }
        };
        codeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCountryCode.setAdapter(codeAdapter);

        spinnerCountry.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                spinnerCountryCode.setSelection(position);
                validatePhoneNumber();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadCountries() {
        String[][] countryData = {
                {"Afghanistan", "+93", "🇦🇫"}, {"Albania", "+355", "🇦🇱"}, {"Algeria", "+213", "🇩🇿"},
                {"Argentina", "+54", "🇦🇷"}, {"Australia", "+61", "🇦🇺"}, {"Bangladesh", "+880", "🇧🇩"},
                {"Brazil", "+55", "🇧🇷"}, {"Canada", "+1", "🇨🇦"}, {"China", "+86", "🇨🇳"},
                {"Egypt", "+20", "🇪🇬"}, {"France", "+33", "🇫🇷"}, {"Germany", "+49", "🇩🇪"},
                {"India", "+91", "🇮🇳"}, {"Indonesia", "+62", "🇮🇩"}, {"Iran", "+98", "🇮🇷"},
                {"Iraq", "+964", "🇮🇶"}, {"Italy", "+39", "🇮🇹"}, {"Japan", "+81", "🇯🇵"},
                {"Malaysia", "+60", "🇲🇾"}, {"Mexico", "+52", "🇲🇽"}, {"Nepal", "+977", "🇳🇵"},
                {"Netherlands", "+31", "🇳🇱"}, {"New Zealand", "+64", "🇳🇿"}, {"Nigeria", "+234", "🇳🇬"},
                {"Pakistan", "+92", "🇵🇰"}, {"Philippines", "+63", "🇵🇭"}, {"Poland", "+48", "🇵🇱"},
                {"Russia", "+7", "🇷🇺"}, {"Saudi Arabia", "+966", "🇸🇦"}, {"Singapore", "+65", "🇸🇬"},
                {"South Africa", "+27", "🇿🇦"}, {"South Korea", "+82", "🇰🇷"}, {"Spain", "+34", "🇪🇸"},
                {"Sweden", "+46", "🇸🇪"}, {"Switzerland", "+41", "🇨🇭"}, {"Thailand", "+66", "🇹🇭"},
                {"Turkey", "+90", "🇹🇷"}, {"UAE", "+971", "🇦🇪"}, {"UK", "+44", "🇬🇧"},
                {"USA", "+1", "🇺🇸"}
        };

        for (String[] data : countryData) {
            countries.add(new Country(data[0], data[1], data[2]));
        }
    }

    private void setupPhoneLengthMap() {
        phoneLengthMap.put("+93", new int[]{9, 11});
        phoneLengthMap.put("+355", new int[]{8, 10});
        phoneLengthMap.put("+213", new int[]{9, 11});
        phoneLengthMap.put("+54", new int[]{8, 12});
        phoneLengthMap.put("+61", new int[]{8, 12});
        phoneLengthMap.put("+880", new int[]{8, 12});
        phoneLengthMap.put("+55", new int[]{8, 12});
        phoneLengthMap.put("+1", new int[]{10, 11});
        phoneLengthMap.put("+86", new int[]{9, 13});
        phoneLengthMap.put("+20", new int[]{10, 12});
        phoneLengthMap.put("+33", new int[]{9, 11});
        phoneLengthMap.put("+49", new int[]{8, 12});
        phoneLengthMap.put("+91", new int[]{10, 12});
        phoneLengthMap.put("+62", new int[]{9, 13});
        phoneLengthMap.put("+98", new int[]{9, 12});
        phoneLengthMap.put("+964", new int[]{9, 12});
        phoneLengthMap.put("+39", new int[]{9, 12});
        phoneLengthMap.put("+81", new int[]{9, 12});
        phoneLengthMap.put("+60", new int[]{8, 12});
        phoneLengthMap.put("+52", new int[]{10, 12});
        phoneLengthMap.put("+977", new int[]{10, 12});
        phoneLengthMap.put("+31", new int[]{8, 12});
        phoneLengthMap.put("+64", new int[]{8, 12});
        phoneLengthMap.put("+234", new int[]{10, 12});
        phoneLengthMap.put("+92", new int[]{9, 12});
        phoneLengthMap.put("+63", new int[]{9, 12});
        phoneLengthMap.put("+48", new int[]{9, 12});
        phoneLengthMap.put("+7", new int[]{10, 12});
        phoneLengthMap.put("+966", new int[]{9, 12});
        phoneLengthMap.put("+65", new int[]{8, 10});
        phoneLengthMap.put("+27", new int[]{9, 12});
        phoneLengthMap.put("+82", new int[]{9, 12});
        phoneLengthMap.put("+34", new int[]{8, 12});
        phoneLengthMap.put("+46", new int[]{8, 12});
        phoneLengthMap.put("+41", new int[]{9, 12});
        phoneLengthMap.put("+66", new int[]{9, 12});
        phoneLengthMap.put("+90", new int[]{10, 12});
        phoneLengthMap.put("+971", new int[]{9, 12});
        phoneLengthMap.put("+44", new int[]{9, 12});
    }

    private int[] getPhoneLengthForCountryCode(String countryCode) {
        if (phoneLengthMap.containsKey(countryCode)) {
            return phoneLengthMap.get(countryCode);
        }
        return new int[]{7, 15};
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        try {
                            String mimeType = getContentResolver().getType(imageUri);
                            if (mimeType == null || (!mimeType.equals("image/jpeg") && !mimeType.equals("image/png"))) {
                                Toast.makeText(this, "Only JPG and PNG images are allowed", Toast.LENGTH_LONG).show();
                                return;
                            }

                            InputStream inputStream = getContentResolver().openInputStream(imageUri);
                            int fileSize = inputStream.available();
                            inputStream.close();

                            if (fileSize > 5 * 1024 * 1024) {
                                Toast.makeText(this, "Image size must be less than 5MB", Toast.LENGTH_LONG).show();
                                return;
                            }

                            inputStream = getContentResolver().openInputStream(imageUri);
                            Bitmap originalBitmap = BitmapFactory.decodeStream(inputStream);
                            selectedBitmap = cropToCircle(originalBitmap);
                            currentImageBytes = convertBitmapToByteArray(selectedBitmap);
                            imageProfile.setImageBitmap(selectedBitmap);
                            Toast.makeText(MainActivity.this, "Image updated!", Toast.LENGTH_SHORT).show();
                            inputStream.close();

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(MainActivity.this, "Failed to load image", Toast.LENGTH_SHORT).show();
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
                                    selectedBitmap = cropToCircle(bitmap);
                                    currentImageBytes = convertBitmapToByteArray(selectedBitmap);
                                    imageProfile.setImageBitmap(selectedBitmap);
                                    Toast.makeText(MainActivity.this, "Image captured!", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
                }
        );
    }

    private void setupClickListeners() {
        tvUploadPhoto.setOnClickListener(v -> showImageSourceDialog());
        btnUploadImage.setOnClickListener(v -> showImageSourceDialog());
        imageProfile.setOnClickListener(v -> showImageSourceDialog());

        tvDob.setOnClickListener(v -> showDatePickerDialog());

        btnSignUp.setOnClickListener(v -> {
            if (validateForm()) {
                saveUserToDatabase();
            }
        });

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void showImageSourceDialog() {
        String[] options = {"Gallery", "Camera"};
        new AlertDialog.Builder(this)
                .setTitle("Select Image Source")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openImagePicker();
                    } else {
                        openCamera();
                    }
                })
                .show();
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

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    101);
            return;
        }

        Intent intent = new Intent(MainActivity.this, CameraActivity.class);
        cameraLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                Toast.makeText(this, "Permission required to select image", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                    tvDob.setText(selectedDate);
                    tvDob.setTextColor(Color.WHITE);
                    tvDob.setError(null);
                }, year, month, day);

        datePickerDialog.show();
    }

    private void addTextWatchers() {
        editFullName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validateFullName();
            }
        });

        editUsername.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validateUsername();
            }
        });

        editMobileNumber.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validatePhoneNumber();
            }
        });

        editEmail.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validateEmail();
            }
        });

        editPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validatePassword();
                validateConfirmPassword();
            }
        });

        editConfirmPassword.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                validateConfirmPassword();
            }
        });

        editAddress.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                editAddress.setError(null);
            }
        });

        editZipCode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                editZipCode.setError(null);
            }
        });
    }

    private void validateFullName() {
        String fullName = editFullName.getText().toString().trim();
        if (fullName.isEmpty()) {
            editFullName.setError("Full name is required");
        } else if (fullName.length() < 3) {
            editFullName.setError("Minimum 3 characters");
        } else if (!fullName.matches("[a-zA-Z\\s]+")) {
            editFullName.setError("Only letters and spaces");
        } else {
            editFullName.setError(null);
        }
    }

    private void validateUsername() {
        String username = editUsername.getText().toString().trim();
        if (username.isEmpty()) {
            editUsername.setError("Username is required");
        } else if (username.length() < 3) {
            editUsername.setError("Minimum 3 characters");
        } else {
            editUsername.setError(null);
        }
    }

    private void validatePhoneNumber() {
        String mobile = editMobileNumber.getText().toString().trim();
        if (mobile.isEmpty()) {
            editMobileNumber.setError("Mobile number is required");
            return;
        }

        String countryCode = spinnerCountryCode.getSelectedItem().toString();
        int[] lengthRange = getPhoneLengthForCountryCode(countryCode);
        int minLen = lengthRange[0];
        int maxLen = lengthRange[1];

        if (mobile.length() < minLen) {
            editMobileNumber.setError("Minimum " + minLen + " digits for this country");
        } else if (mobile.length() > maxLen) {
            editMobileNumber.setError("Maximum " + maxLen + " digits for this country");
        } else {
            editMobileNumber.setError(null);
        }
    }

    private void validateEmail() {
        String email = editEmail.getText().toString().trim();
        if (email.isEmpty()) {
            editEmail.setError("Email is required");
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Invalid email format");
        } else {
            editEmail.setError(null);
        }
    }

    private void validatePassword() {
        String password = editPassword.getText().toString().trim();
        if (password.isEmpty()) {
            editPassword.setError("Password is required");
        } else if (password.length() < 8) {
            editPassword.setError("Minimum 8 characters");
        } else if (!password.matches(".*[a-zA-Z].*") || !password.matches(".*[0-9].*")) {
            editPassword.setError("Must contain letters and numbers");
        } else {
            editPassword.setError(null);
        }
    }

    private void validateConfirmPassword() {
        String password = editPassword.getText().toString().trim();
        String confirm = editConfirmPassword.getText().toString().trim();

        if (confirm.isEmpty()) {
            editConfirmPassword.setError("Please confirm your password");
        } else if (!password.equals(confirm)) {
            editConfirmPassword.setError("Passwords do not match");
        } else {
            editConfirmPassword.setError(null);
        }
    }

    private void setupMobileNumberFilter() {
        editMobileNumber.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String input = s.toString();
                if (!input.isEmpty() && !input.matches("\\d*")) {
                    s.delete(s.length() - 1, s.length());
                }
                if (s.length() > 15) {
                    s.delete(15, s.length());
                }
            }
        });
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

    private boolean validateForm() {
        boolean isValid = true;

        if (currentImageBytes == null || currentImageBytes.length == 0) {
            Toast.makeText(this, "Please upload a profile picture!", Toast.LENGTH_LONG).show();
            isValid = false;
        }

        String username = editUsername.getText().toString().trim();
        if (username.isEmpty() || username.length() < 3) {
            editUsername.setError("Valid username required");
            isValid = false;
        }

        String fullName = editFullName.getText().toString().trim();
        if (fullName.isEmpty() || fullName.length() < 3 || !fullName.matches("[a-zA-Z\\s]+")) {
            editFullName.setError("Valid full name required");
            isValid = false;
        }

        String dob = tvDob.getText().toString().trim();
        if (dob.equals("Select Date of Birth") || dob.isEmpty()) {
            tvDob.setError("Date of birth is required");
            isValid = false;
        }

        String mobile = editMobileNumber.getText().toString().trim();
        if (mobile.isEmpty()) {
            editMobileNumber.setError("Mobile number is required");
            isValid = false;
        } else {
            if (userDatabase != null) {
                try {
                    User existingUser = userDatabase.userDao().getUserByPhone(mobile);
                    if (existingUser != null) {
                        editMobileNumber.setError("Phone number already registered");
                        isValid = false;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        // Email validation with duplicate check
        String email = editEmail.getText().toString().trim();
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Valid email required");
            isValid = false;
        } else {
            // NEW: Check if email is already registered
            if (userDatabase != null) {
                try {
                    User existingUser = userDatabase.userDao().getUserByEmail(email);
                    if (existingUser != null) {
                        editEmail.setError("Email already registered");
                        isValid = false;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        if (radioGroupGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        String address = editAddress.getText().toString().trim();
        if (address.isEmpty()) {
            editAddress.setError("Address is required");
            isValid = false;
        }

        String zipCode = editZipCode.getText().toString().trim();
        if (zipCode.isEmpty()) {
            editZipCode.setError("Zip code is required");
            isValid = false;
        }

        String password = editPassword.getText().toString().trim();
        if (password.isEmpty() || password.length() < 8 || !password.matches(".*[a-zA-Z].*") || !password.matches(".*[0-9].*")) {
            editPassword.setError("Password must be 8+ chars with letters and numbers");
            isValid = false;
        }

        String confirm = editConfirmPassword.getText().toString().trim();
        if (confirm.isEmpty() || !password.equals(confirm)) {
            editConfirmPassword.setError("Passwords do not match");
            isValid = false;
        }

        return isValid;
    }

    private void saveUserToDatabase() {
        if (userDatabase == null) {
            Toast.makeText(this, "Database not initialized. Please restart app.", Toast.LENGTH_LONG).show();
            return;
        }

        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        RadioButton selectedGender = findViewById(selectedGenderId);
        String gender = selectedGender.getText().toString();

        Country selectedCountry = (Country) spinnerCountry.getSelectedItem();
        String country = selectedCountry != null ? selectedCountry.getName() : "Not selected";
        String countryCode = selectedCountry != null ? selectedCountry.getCode() : "Not selected";

        final String userName = editUsername.getText().toString().trim();
        final String userEmail = editEmail.getText().toString().trim();
        final String userMobile = editMobileNumber.getText().toString().trim();
        final String userDob = tvDob.getText().toString().trim();
        final String userFullName = editFullName.getText().toString().trim();
        final String userAddress = editAddress.getText().toString().trim() + "\nCountry: " + country;
        final String userZipCode = editZipCode.getText().toString().trim();
        final String userPassword = editPassword.getText().toString().trim();

        try {
            String salt = PasswordHelper.generateSalt();
            String passwordHash = PasswordHelper.hashPassword(userPassword, salt);

            User user = new User(
                    userName,
                    userFullName,
                    userDob,
                    gender,
                    countryCode,
                    userMobile,
                    userEmail,
                    userAddress,
                    userZipCode,
                    passwordHash,
                    salt,
                    ""
            );

            user.setProfileImage(currentImageBytes);

            btnSignUp.setEnabled(false);
            btnSignUp.setText("Registering...");

            new Thread(() -> {
                try {
                    long userId = userDatabase.userDao().insertUser(user);

                    runOnUiThread(() -> {
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Create Account");

                        if (userId > 0) {
                            clearForm();
                            Intent successIntent = new Intent(MainActivity.this, SuccessActivity.class);
                            successIntent.putExtra("user_email", userEmail);
                            startActivity(successIntent);
                            Toast.makeText(MainActivity.this, "User Registered Successfully!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Registration failed. Please try again.", Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(() -> {
                        btnSignUp.setEnabled(true);
                        btnSignUp.setText("Create Account");
                        Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void clearForm() {
        editUsername.setText("");
        editFullName.setText("");
        tvDob.setText("Select Date of Birth");
        tvDob.setTextColor(Color.parseColor("#64748B"));
        tvDob.setError(null);
        editMobileNumber.setText("");
        editEmail.setText("");
        editAddress.setText("");
        editZipCode.setText("");
        editPassword.setText("");
        editConfirmPassword.setText("");
        radioGroupGender.clearCheck();
        if (spinnerCountry.getCount() > 0) {
            spinnerCountry.setSelection(0);
        }
        if (spinnerCountryCode.getCount() > 0) {
            spinnerCountryCode.setSelection(0);
        }
        imageProfile.setImageResource(R.drawable.ic_launcher_foreground);
        currentImageBytes = null;
        selectedBitmap = null;
        editUsername.requestFocus();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View view = getCurrentFocus();
            if (view instanceof EditText) {
                view.clearFocus();
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
        return super.onTouchEvent(event);
    }

    private static class Country {
        private String name, code, flag;

        Country(String name, String code, String flag) {
            this.name = name;
            this.code = code;
            this.flag = flag;
        }

        String getName() { return name; }
        String getCode() { return code; }
        String getFlag() { return flag; }

        @Override
        public String toString() {
            return flag + " " + name;
        }
    }
}