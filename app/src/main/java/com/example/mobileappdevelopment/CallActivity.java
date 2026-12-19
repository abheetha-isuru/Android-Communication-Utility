package com.example.mobileappdevelopment;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CallActivity extends AppCompatActivity {

    private EditText etPhoneNumber;
    private LinearLayout btnCall, btnEmergency, btnSupport, btnDemo;
    private RecyclerView rvCallHistory;
    private LinearLayout llEmpty;
    private LinearLayout llCallStatus;
    private TextView tvCallStatus, tvCallNumber, tvCallTimer;

    private TextView tabAll, tabReceived, tabOutgoing, tabMissed;
    private String currentTab = "all";

    private static final int CALL_PERMISSION_REQUEST_CODE = 100;
    private static final int PHONE_STATE_PERMISSION_REQUEST_CODE = 101;
    private static final int READ_CALL_LOG_PERMISSION_REQUEST_CODE = 102;
    private static final int READ_CONTACTS_PERMISSION_REQUEST_CODE = 103;

    private UserDatabase userDatabase;
    private int currentUserId = -1;
    private String userEmail;

    private CallHistoryAdapter adapter;
    private List<com.example.mobileappdevelopment.CallLog> callLogList = new ArrayList<>();

    private Handler timerHandler = new Handler(Looper.getMainLooper());
    private Handler uiHandler = new Handler(Looper.getMainLooper());
    private Runnable timerRunnable;
    private Runnable hideStatusRunnable;
    private Runnable connectStatusRunnable; // delayed "Connected" update for outgoing
    private int callDurationSeconds = 0;
    private boolean isCallActive = false;
    private String currentCallNumber = "";

    private String incomingCallNumber = "";
    private boolean isIncomingCall = false;
    private boolean wasIncomingAnswered = false;

    private TelephonyManager telephonyManager;
    private PhoneStateListener phoneStateListener;
    private boolean isListenerRegistered = false;

    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    private static final String PREF_CALL_SYNC = "call_sync";
    private static final String KEY_LAST_SYNC_TIME = "last_sync_time";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupTabs();
        initDatabase();
        checkPermissions();
        setupPhoneStateListener();

        rvCallHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CallHistoryAdapter(callLogList);
        rvCallHistory.setAdapter(adapter);

        setupClickListeners();
        loadCallHistory("all");
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CALL_LOG},
                    READ_CALL_LOG_PERMISSION_REQUEST_CODE);
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    READ_CONTACTS_PERMISSION_REQUEST_CODE);
        }
    }

    private void initViews() {
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        btnCall = findViewById(R.id.btnCall);
        btnEmergency = findViewById(R.id.btnEmergency);
        btnSupport = findViewById(R.id.btnSupport);
        btnDemo = findViewById(R.id.btnDemo);
        rvCallHistory = findViewById(R.id.rvCallHistory);
        llEmpty = findViewById(R.id.llEmpty);

        llCallStatus = findViewById(R.id.llCallStatus);
        tvCallStatus = findViewById(R.id.tvCallStatus);
        tvCallNumber = findViewById(R.id.tvCallNumber);
        tvCallTimer = findViewById(R.id.tvCallTimer);

        tabAll = findViewById(R.id.tabAll);
        tabReceived = findViewById(R.id.tabReceived);
        tabOutgoing = findViewById(R.id.tabOutgoing);
        tabMissed = findViewById(R.id.tabMissed);

        llCallStatus.setVisibility(View.GONE);
    }

    private void initDatabase() {
        userEmail = getIntent().getStringExtra("user_email");
        if (userEmail == null || userEmail.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("session", MODE_PRIVATE);
            userEmail = prefs.getString("user_email", null);
        }

        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        try {
            userDatabase = UserDatabase.getInstance(this);
            if (userDatabase == null) {
                Toast.makeText(this, "Database initialization failed", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            executorService.execute(() -> {
                try {
                    User user = userDatabase.userDao().getUserByEmail(userEmail);
                    runOnUiThread(() -> {
                        if (user != null) {
                            currentUserId = user.getId();
                            Log.d("CallActivity", "User ID: " + currentUserId);
                            loadCallHistory(currentTab);
                            syncSystemCallLogs();
                        } else {
                            Toast.makeText(CallActivity.this, "User not found.", Toast.LENGTH_LONG).show();
                            finish();
                        }
                    });
                } catch (Exception e) {
                    Log.e("CallActivity", "DB error: " + e.getMessage());
                    runOnUiThread(() -> {
                        Toast.makeText(CallActivity.this, "Error loading user", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }
            });

        } catch (Exception e) {
            Log.e("CallActivity", "DB init error: " + e.getMessage());
            Toast.makeText(this, "Database error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupPhoneStateListener() {
        telephonyManager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE},
                    PHONE_STATE_PERMISSION_REQUEST_CODE);
            return;
        }

        registerPhoneStateListener();
    }

    private void registerPhoneStateListener() {
        if (telephonyManager == null) return;

        if (isListenerRegistered) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
            isListenerRegistered = false;
        }

        phoneStateListener = new PhoneStateListener() {
            @Override
            public void onCallStateChanged(int state, String phoneNumber) {
                super.onCallStateChanged(state, phoneNumber);
                Log.d("CallActivity", "State changed: " + state + ", number: " + phoneNumber);

                runOnUiThread(() -> {
                    switch (state) {
                        case TelephonyManager.CALL_STATE_RINGING:
                            incomingCallNumber = (phoneNumber != null) ? phoneNumber : "";
                            isIncomingCall = true;
                            wasIncomingAnswered = false;
                            currentCallNumber = incomingCallNumber;
                            showCallStatus("Incoming Call...", incomingCallNumber);
                            break;

                        case TelephonyManager.CALL_STATE_OFFHOOK:
                            if (isIncomingCall && !wasIncomingAnswered) {
                                wasIncomingAnswered = true;
                            }
                            // For incoming: set to "Connected" immediately.
                            // For outgoing: do NOT change status – keep "Calling..." (already set in initiateCall).
                            if (isIncomingCall) {
                                showCallStatus("Connected", currentCallNumber);
                            }
                            // Start timer only once (prevents multiple starts)
                            if (!isCallActive) {
                                startCallTimer(); // timer will start, status remains unchanged
                            }
                            break;

                        case TelephonyManager.CALL_STATE_IDLE:
                            if (isCallActive) {
                                endCall();
                            }
                            hideCallStatusAfterDelay(2000);
                            syncSystemCallLogs();
                            // Reset incoming call flags
                            isIncomingCall = false;
                            wasIncomingAnswered = false;
                            break;
                    }
                });
            }
        };

        try {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE);
            isListenerRegistered = true;
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private void hideCallStatusAfterDelay(long delayMs) {
        if (hideStatusRunnable != null) {
            uiHandler.removeCallbacks(hideStatusRunnable);
        }
        hideStatusRunnable = () -> {
            llCallStatus.setVisibility(View.GONE);
            hideStatusRunnable = null;
        };
        uiHandler.postDelayed(hideStatusRunnable, delayMs);
    }

    // ===== SYSTEM CALL LOG SYNC =====
    private void syncSystemCallLogs() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG)
                != PackageManager.PERMISSION_GRANTED) {
            Log.w("CallActivity", "READ_CALL_LOG permission not granted");
            return;
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            executorService.execute(() -> {
                SharedPreferences prefs = getSharedPreferences(PREF_CALL_SYNC, MODE_PRIVATE);
                long lastSyncTime = prefs.getLong(KEY_LAST_SYNC_TIME, 0L);

                Cursor cursor = null;
                try {
                    String[] projection = {
                            CallLog.Calls._ID,
                            CallLog.Calls.NUMBER,
                            CallLog.Calls.TYPE,
                            CallLog.Calls.DURATION,
                            CallLog.Calls.DATE
                    };
                    String selection = CallLog.Calls.DATE + " > ?";
                    String[] selectionArgs = {String.valueOf(lastSyncTime)};
                    String order = CallLog.Calls.DATE + " ASC";

                    cursor = getContentResolver().query(
                            CallLog.Calls.CONTENT_URI,
                            projection,
                            selection,
                            selectionArgs,
                            order
                    );

                    long maxDate = lastSyncTime;
                    int count = 0;

                    if (cursor != null && cursor.moveToFirst()) {
                        int numberIndex = cursor.getColumnIndex(CallLog.Calls.NUMBER);
                        int typeIndex = cursor.getColumnIndex(CallLog.Calls.TYPE);
                        int durationIndex = cursor.getColumnIndex(CallLog.Calls.DURATION);
                        int dateIndex = cursor.getColumnIndex(CallLog.Calls.DATE);

                        if (numberIndex == -1 || typeIndex == -1 || durationIndex == -1 || dateIndex == -1) {
                            Log.e("CallActivity", "Required call log columns missing");
                            cursor.close();
                            return;
                        }

                        do {
                            String number = cursor.getString(numberIndex);
                            if (TextUtils.isEmpty(number)) continue;

                            int type = cursor.getInt(typeIndex);
                            int duration = cursor.getInt(durationIndex);
                            long dateMillis = cursor.getLong(dateIndex);

                            String status;
                            if (type == CallLog.Calls.INCOMING_TYPE) {
                                status = "incoming";
                            } else if (type == CallLog.Calls.OUTGOING_TYPE) {
                                status = "outgoing";
                            } else if (type == CallLog.Calls.MISSED_TYPE) {
                                status = "missed";
                            } else {
                                continue;
                            }

                            if (!callAlreadyExists(number, dateMillis, status)) {
                                saveCallLogToLocal(number, status, duration, dateMillis);
                                count++;
                            }

                            if (dateMillis > maxDate) {
                                maxDate = dateMillis;
                            }
                        } while (cursor.moveToNext());
                    }

                    if (maxDate > lastSyncTime) {
                        prefs.edit().putLong(KEY_LAST_SYNC_TIME, maxDate).apply();
                        Log.d("CallActivity", "Synced " + count + " new call logs. Last sync: " + maxDate);
                    } else {
                        Log.d("CallActivity", "No new call logs found.");
                    }

                    runOnUiThread(() -> loadCallHistory(currentTab));

                } catch (SecurityException e) {
                    Log.e("CallActivity", "Permission denied to read call log");
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                }
            });
        }, 500);
    }

    private boolean callAlreadyExists(String number, long dateMillis, String status) {
        if (userDatabase == null || currentUserId == -1) return false;
        try {
            List<com.example.mobileappdevelopment.CallLog> existing = userDatabase.callLogDao()
                    .getCallLogsByUserAndStatus(currentUserId, status);
            for (com.example.mobileappdevelopment.CallLog log : existing) {
                if (log.getRecipientNumber().equals(number)) {
                    try {
                        Date logDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                .parse(log.getCallTimestamp());
                        long diff = Math.abs(logDate.getTime() - dateMillis);
                        if (diff < 2000) {
                            return true;
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private void saveCallLogToLocal(String number, String status, int duration, long dateMillis) {
        if (userDatabase == null || currentUserId == -1) {
            Log.e("CallActivity", "Cannot save call log - user not logged in");
            return;
        }

        executorService.execute(() -> {
            try {
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date(dateMillis));

                com.example.mobileappdevelopment.CallLog callLog =
                        new com.example.mobileappdevelopment.CallLog(
                                currentUserId,
                                number,
                                "+1",
                                timestamp,
                                duration,
                                status
                        );

                userDatabase.callLogDao().insertCallLog(callLog);
                Log.d("CallActivity", "Call log saved: " + number + " (" + status + ") duration: " + duration);
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("CallActivity", "Failed to save call log: " + e.getMessage());
            }
        });
    }

    private void showCallStatus(String status, String number) {
        if (hideStatusRunnable != null) {
            uiHandler.removeCallbacks(hideStatusRunnable);
            hideStatusRunnable = null;
        }
        // Cancel any pending "Connected" transition for outgoing calls
        if (connectStatusRunnable != null) {
            uiHandler.removeCallbacks(connectStatusRunnable);
            connectStatusRunnable = null;
        }

        llCallStatus.setVisibility(View.VISIBLE);
        tvCallStatus.setText(status);
        tvCallNumber.setText(number != null ? number : currentCallNumber);
        tvCallTimer.setVisibility(View.GONE);
        if (status.contains("Ringing") || status.contains("Incoming")) {
            tvCallStatus.setTextColor(getColor(android.R.color.holo_orange_light));
        } else if (status.contains("Connected")) {
            tvCallStatus.setTextColor(getColor(android.R.color.holo_green_light));
        } else if (status.contains("Missed") || status.contains("Ended")) {
            tvCallStatus.setTextColor(getColor(android.R.color.holo_red_light));
        } else {
            tvCallStatus.setTextColor(getColor(android.R.color.holo_blue_light));
        }
    }

    private void startCallTimer() {
        isCallActive = true;
        callDurationSeconds = 0;
        if (currentCallNumber == null || currentCallNumber.isEmpty()) {
            currentCallNumber = etPhoneNumber.getText().toString().trim();
        }

        runOnUiThread(() -> {
            // Ensure the status container is visible
            llCallStatus.setVisibility(View.VISIBLE);
            // Show the timer
            tvCallTimer.setVisibility(View.VISIBLE);
            tvCallTimer.setText("00:00");
            // DO NOT change status or color here – leave it as set by previous calls
        });

        timerHandler.removeCallbacks(timerRunnable);
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                if (isCallActive) {
                    callDurationSeconds++;
                    int minutes = callDurationSeconds / 60;
                    int seconds = callDurationSeconds % 60;
                    String timeStr = String.format("%02d:%02d", minutes, seconds);
                    runOnUiThread(() -> tvCallTimer.setText(timeStr));
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void endCall() {
        isCallActive = false;
        timerHandler.removeCallbacks(timerRunnable);
        if (connectStatusRunnable != null) {
            uiHandler.removeCallbacks(connectStatusRunnable);
            connectStatusRunnable = null;
        }

        runOnUiThread(() -> {
            tvCallStatus.setText("Call Ended");
            tvCallStatus.setTextColor(getColor(android.R.color.holo_red_light));
            tvCallTimer.setVisibility(View.GONE);
        });
    }

    private void setupTabs() {
        tabAll.setOnClickListener(v -> {
            setActiveTab(tabAll);
            currentTab = "all";
            loadCallHistory("all");
        });
        tabReceived.setOnClickListener(v -> {
            setActiveTab(tabReceived);
            currentTab = "received";
            loadCallHistory("incoming");
        });
        tabOutgoing.setOnClickListener(v -> {
            setActiveTab(tabOutgoing);
            currentTab = "outgoing";
            loadCallHistory("outgoing");
        });
        tabMissed.setOnClickListener(v -> {
            setActiveTab(tabMissed);
            currentTab = "missed";
            loadCallHistory("missed");
        });
    }

    private void setActiveTab(TextView activeTab) {
        tabAll.setTextColor(getColor(android.R.color.darker_gray));
        tabReceived.setTextColor(getColor(android.R.color.darker_gray));
        tabOutgoing.setTextColor(getColor(android.R.color.darker_gray));
        tabMissed.setTextColor(getColor(android.R.color.darker_gray));
        activeTab.setTextColor(getColor(android.R.color.holo_blue_light));
    }

    private void setupClickListeners() {
        btnCall.setOnClickListener(v -> makePhoneCall());
        btnEmergency.setOnClickListener(v -> {
            etPhoneNumber.setText("911");
            makePhoneCall();
        });
        btnSupport.setOnClickListener(v -> {
            etPhoneNumber.setText("18001234567");
            makePhoneCall();
        });
        btnDemo.setOnClickListener(v -> {
            etPhoneNumber.setText("+1234567890");
            makePhoneCall();
        });
    }

    private void makePhoneCall() {
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        if (TextUtils.isEmpty(phoneNumber)) {
            etPhoneNumber.setError("Please enter a phone number");
            etPhoneNumber.requestFocus();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PERMISSION_REQUEST_CODE);
            return;
        }

        initiateCall(phoneNumber);
    }

    private void initiateCall(String phoneNumber) {
        try {
            currentCallNumber = phoneNumber;
            // Show "Calling..." immediately
            showCallStatus("Calling...", phoneNumber);

            // Schedule a delayed update to "Connected" after 3 seconds (only if call is still active)
            // This simulates the call being answered; if the call ends before, it's cancelled.
            if (connectStatusRunnable != null) {
                uiHandler.removeCallbacks(connectStatusRunnable);
            }
            connectStatusRunnable = () -> {
                // Only change status if the call is still active (not ended)
                if (isCallActive) {
                    runOnUiThread(() -> {
                        tvCallStatus.setText("Connected");
                        tvCallStatus.setTextColor(getColor(android.R.color.holo_green_light));
                    });
                }
                connectStatusRunnable = null;
            };
            uiHandler.postDelayed(connectStatusRunnable, 3000);

            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + phoneNumber));

            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                    == PackageManager.PERMISSION_GRANTED) {
                startActivity(callIntent);
                Toast.makeText(this, "Calling " + phoneNumber + "...", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to make call: " + e.getMessage(), Toast.LENGTH_LONG).show();
            llCallStatus.setVisibility(View.GONE);
        }
    }

    private void loadCallHistory(String filterType) {
        if (userDatabase == null || currentUserId == -1) {
            llEmpty.setVisibility(View.VISIBLE);
            rvCallHistory.setVisibility(View.GONE);
            return;
        }

        executorService.execute(() -> {
            try {
                List<com.example.mobileappdevelopment.CallLog> logs;
                if ("all".equals(filterType)) {
                    logs = userDatabase.callLogDao().getCallLogsByUser(currentUserId);
                } else {
                    logs = userDatabase.callLogDao().getCallLogsByUserAndStatus(currentUserId, filterType);
                }

                final List<com.example.mobileappdevelopment.CallLog> finalLogs = logs != null ? logs : new ArrayList<>();
                runOnUiThread(() -> {
                    if (finalLogs.isEmpty()) {
                        llEmpty.setVisibility(View.VISIBLE);
                        rvCallHistory.setVisibility(View.GONE);
                    } else {
                        llEmpty.setVisibility(View.GONE);
                        rvCallHistory.setVisibility(View.VISIBLE);
                        callLogList.clear();
                        callLogList.addAll(finalLogs);
                        adapter.notifyDataSetChanged();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    llEmpty.setVisibility(View.VISIBLE);
                    rvCallHistory.setVisibility(View.GONE);
                });
            }
        });
    }

    private String getContactNameFromNumber(String phoneNumber) {
        if (TextUtils.isEmpty(phoneNumber)) return null;

        String normalized = phoneNumber.replaceAll("[\\s\\-()]", "");
        try {
            String[] candidates = {phoneNumber, normalized};
            for (String num : candidates) {
                if (TextUtils.isEmpty(num)) continue;
                Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(num));
                String[] projection = {ContactsContract.PhoneLookup.DISPLAY_NAME};
                Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        String name = cursor.getString(nameIndex);
                        cursor.close();
                        if (!TextUtils.isEmpty(name)) {
                            return name;
                        }
                    }
                    cursor.close();
                }
            }
        } catch (SecurityException e) {
            Log.w("CallActivity", "No contact permission");
        }
        return null;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                String phoneNumber = etPhoneNumber.getText().toString().trim();
                if (!TextUtils.isEmpty(phoneNumber)) {
                    initiateCall(phoneNumber);
                }
            } else {
                Toast.makeText(this, "Call permission denied.", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == PHONE_STATE_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                registerPhoneStateListener();
            } else {
                Toast.makeText(this, "Phone state permission denied.", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == READ_CALL_LOG_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Call log permission granted", Toast.LENGTH_SHORT).show();
                syncSystemCallLogs();
            } else {
                Toast.makeText(this, "Call log permission needed for call history", Toast.LENGTH_LONG).show();
            }
        }
        if (requestCode == READ_CONTACTS_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Contacts permission granted", Toast.LENGTH_SHORT).show();
                loadCallHistory(currentTab);
            } else {
                Toast.makeText(this, "Contacts permission needed for contact names", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userDatabase != null && userEmail != null && !userEmail.isEmpty()) {
            executorService.execute(() -> {
                try {
                    User user = userDatabase.userDao().getUserByEmail(userEmail);
                    runOnUiThread(() -> {
                        if (user != null) {
                            currentUserId = user.getId();
                            loadCallHistory(currentTab);
                            syncSystemCallLogs();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
        if (!isListenerRegistered) {
            registerPhoneStateListener();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        timerHandler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
        uiHandler.removeCallbacks(hideStatusRunnable);
        if (connectStatusRunnable != null) {
            uiHandler.removeCallbacks(connectStatusRunnable);
        }
        if (telephonyManager != null && phoneStateListener != null && isListenerRegistered) {
            try {
                telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE);
                isListenerRegistered = false;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // ============ ADAPTER ============

    private class CallHistoryAdapter extends RecyclerView.Adapter<CallHistoryAdapter.ViewHolder> {

        private List<com.example.mobileappdevelopment.CallLog> items;

        public CallHistoryAdapter(List<com.example.mobileappdevelopment.CallLog> items) {
            this.items = items;
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_call_log, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            com.example.mobileappdevelopment.CallLog log = items.get(position);
            String number = log.getRecipientNumber();

            String contactName = getContactNameFromNumber(number);
            holder.tvNumber.setText(contactName != null ? contactName : (number != null ? number : "No Number"));

            String status = log.getCallStatus();
            String statusDisplay = status.substring(0, 1).toUpperCase() + status.substring(1);
            holder.tvStatus.setText(statusDisplay);

            int tintColor;
            if ("outgoing".equals(status)) {
                tintColor = getColor(android.R.color.holo_blue_light);
                holder.tvStatus.setTextColor(tintColor);
            } else if ("incoming".equals(status)) {
                tintColor = getColor(android.R.color.holo_green_light);
                holder.tvStatus.setTextColor(tintColor);
            } else {
                tintColor = getColor(android.R.color.holo_red_light);
                holder.tvStatus.setTextColor(tintColor);
            }
            ImageViewCompat.setImageTintList(holder.ivCallIcon, android.content.res.ColorStateList.valueOf(tintColor));

            if (log.getCallDuration() > 0) {
                int mins = log.getCallDuration() / 60;
                int secs = log.getCallDuration() % 60;
                holder.tvStatus.setText(statusDisplay + " (" + String.format("%02d:%02d", mins, secs) + ")");
            }

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                Date date = sdf.parse(log.getCallTimestamp());
                SimpleDateFormat displayFormat = new SimpleDateFormat("h:mm a, MMM dd", Locale.getDefault());
                holder.tvTime.setText(displayFormat.format(date));
            } catch (Exception e) {
                holder.tvTime.setText(log.getCallTimestamp());
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNumber, tvStatus, tvTime;
            ImageView ivCallIcon;

            ViewHolder(View itemView) {
                super(itemView);
                tvNumber = itemView.findViewById(R.id.tvNumber);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                tvTime = itemView.findViewById(R.id.tvTime);
                ivCallIcon = itemView.findViewById(R.id.ivCallIcon);
            }
        }
    }
}