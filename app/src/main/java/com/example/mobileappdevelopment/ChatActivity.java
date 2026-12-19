package com.example.mobileappdevelopment;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.ContentObserver;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private LinearLayout btnSend;
    private LinearLayout btnAttachment;
    private LinearLayout inputContainer;
    private View rootView;

    private MessageAdapter messageAdapter;
    private List<MessageItem> messageList = new ArrayList<>();

    private String contactName;
    private String phoneNumber;
    private long threadId;

    private static final int PERMISSION_REQUEST_CODE = 200;

    private Uri selectedAttachmentUri;
    private String selectedAttachmentName;

    private ContentObserver smsObserver;
    private ActivityResultLauncher<String> filePickerLauncher;
    private UnreadTracker unreadTracker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        contactName = getIntent().getStringExtra("contact_name");
        phoneNumber = getIntent().getStringExtra("phone_number");

        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(this, "No phone number provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        unreadTracker = new UnreadTracker(this);

        // Get thread_id for this conversation
        threadId = getThreadId(phoneNumber);

        // Mark as read using thread_id
        if (threadId > 0) {
            unreadTracker.markAsRead(threadId);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(contactName != null ? contactName : phoneNumber);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnAttachment = findViewById(R.id.btnAttachment);
        inputContainer = findViewById(R.id.inputContainer);
        rootView = findViewById(android.R.id.content);

        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        messageAdapter = new MessageAdapter(messageList);
        rvMessages.setAdapter(messageAdapter);

        setupFilePicker();

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        btnSend.setOnClickListener(v -> sendMessage());

        btnAttachment.setOnClickListener(v -> {
            if (hasAllPermissions()) {
                filePickerLauncher.launch("*/*");
            } else {
                requestAllPermissions();
            }
        });

        detectKeyboard();
        checkAndRequestPermissions();
        loadMessages();
        setupSmsObserver();
    }

    private long getThreadId(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return 0;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return 0;
        }

        Cursor cursor = null;
        try {
            String[] projection = {"thread_id"};
            String selection = "address = ?";
            String[] selectionArgs = {phoneNumber};

            cursor = getContentResolver().query(
                    Uri.parse("content://sms/"),
                    projection,
                    selection,
                    selectionArgs,
                    "date DESC LIMIT 1"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int threadIdIndex = cursor.getColumnIndex("thread_id");
                return cursor.getLong(threadIdIndex);
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return 0;
    }

    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedAttachmentUri = uri;
                        selectedAttachmentName = getFileNameFromUri(uri);
                        Toast.makeText(this, "📎 Attached: " + selectedAttachmentName, Toast.LENGTH_SHORT).show();
                        etMessage.setText("📎 " + selectedAttachmentName + "\n");
                        etMessage.setSelection(etMessage.getText().length());
                    }
                }
        );
    }

    private String getFileNameFromUri(Uri uri) {
        String fileName = "file";
        if (uri.getPath() != null) {
            String path = uri.getPath();
            int lastSlash = path.lastIndexOf('/');
            if (lastSlash >= 0) {
                fileName = path.substring(lastSlash + 1);
            }
        }
        return fileName;
    }

    private boolean hasAllPermissions() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestAllPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.SEND_SMS);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.READ_SMS);
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE);
        }
    }

    private void detectKeyboard() {
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                if (keypadHeight > screenHeight * 0.15) {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (!messageList.isEmpty()) {
                                rvMessages.smoothScrollToPosition(messageList.size() - 1);
                            }
                        }
                    }, 200);
                }
            }
        });
    }

    private void setupSmsObserver() {
        smsObserver = new ContentObserver(new Handler()) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                super.onChange(selfChange, uri);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (threadId > 0) {
                            unreadTracker.markAsRead(threadId);
                        }
                        loadMessages();
                    }
                });
            }
        };

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            getContentResolver().registerContentObserver(
                    Uri.parse("content://sms/"),
                    true,
                    smsObserver
            );
        }
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> permissions = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.SEND_SMS);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_SMS);
            }

            if (!permissions.isEmpty()) {
                ActivityCompat.requestPermissions(this,
                        permissions.toArray(new String[0]),
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    PERMISSION_REQUEST_CODE);
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();

            if (selectedAttachmentUri != null && selectedAttachmentName != null) {
                String fullMessage = message + "\n\n📎 Attachment: " + selectedAttachmentName;
                ArrayList<String> parts = smsManager.divideMessage(fullMessage);
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null);
                saveMessageToSent(fullMessage);
                addMessageToUI(fullMessage);
                selectedAttachmentUri = null;
                selectedAttachmentName = null;
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
                saveMessageToSent(message);
                addMessageToUI(message);
            }

            etMessage.setText("");

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to send message: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void addMessageToUI(String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
        MessageItem msg = new MessageItem(message, sdf.format(new Date()), true);
        messageList.add(msg);
        messageAdapter.notifyItemInserted(messageList.size() - 1);
        rvMessages.smoothScrollToPosition(messageList.size() - 1);
        Toast.makeText(this, "Message sent!", Toast.LENGTH_SHORT).show();
    }

    private void saveMessageToSent(String message) {
        try {
            ContentValues values = new ContentValues();
            values.put("address", phoneNumber);
            values.put("body", message);
            values.put("date", System.currentTimeMillis());
            values.put("read", 1);
            values.put("type", Telephony.TextBasedSmsColumns.MESSAGE_TYPE_SENT);

            getContentResolver().insert(Uri.parse("content://sms/sent"), values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadMessages() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        messageList.clear();

        String[] projection = new String[]{
                "body",
                "date",
                "type"
        };

        String selection = "address = ?";
        String[] selectionArgs = new String[]{phoneNumber};

        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(
                    Uri.parse("content://sms/"),
                    projection,
                    selection,
                    selectionArgs,
                    "date ASC"
            );

            if (cursor != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());

                while (cursor.moveToNext()) {
                    int bodyIndex = cursor.getColumnIndex("body");
                    int dateIndex = cursor.getColumnIndex("date");
                    int typeIndex = cursor.getColumnIndex("type");

                    String body = cursor.getString(bodyIndex);
                    long date = cursor.getLong(dateIndex);
                    int type = cursor.getInt(typeIndex);

                    boolean isSent = (type == Telephony.TextBasedSmsColumns.MESSAGE_TYPE_SENT);
                    MessageItem msg = new MessageItem(
                            body != null ? body : "",
                            sdf.format(new Date(date)),
                            isSent
                    );
                    messageList.add(msg);
                }
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to read SMS", Toast.LENGTH_SHORT).show();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        messageAdapter.notifyDataSetChanged();
        if (!messageList.isEmpty()) {
            rvMessages.smoothScrollToPosition(messageList.size() - 1);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                loadMessages();
                Toast.makeText(this, "SMS permissions granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS permissions required", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (threadId > 0) {
            unreadTracker.markAsRead(threadId);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            loadMessages();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (smsObserver != null) {
            try {
                getContentResolver().unregisterContentObserver(smsObserver);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static class MessageItem {
        public String message;
        public String time;
        public boolean isSent;

        public MessageItem(String message, String time, boolean isSent) {
            this.message = message;
            this.time = time;
            this.isSent = isSent;
        }
    }

    private class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        private final List<MessageItem> items;

        private static final int VIEW_TYPE_SENT = 1;
        private static final int VIEW_TYPE_RECEIVED = 2;

        MessageAdapter(List<MessageItem> items) {
            this.items = items;
        }

        @Override
        public int getItemViewType(int position) {
            return items.get(position).isSent ? VIEW_TYPE_SENT : VIEW_TYPE_RECEIVED;
        }

        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());

            if (viewType == VIEW_TYPE_SENT) {
                View view = inflater.inflate(R.layout.item_message_sent, parent, false);
                return new SentViewHolder(view);
            } else {
                View view = inflater.inflate(R.layout.item_message_received, parent, false);
                return new ReceivedViewHolder(view);
            }
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            MessageItem item = items.get(position);

            if (holder instanceof SentViewHolder) {
                SentViewHolder sentHolder = (SentViewHolder) holder;
                sentHolder.tvMessage.setText(item.message);
                sentHolder.tvTime.setText(item.time);
                sentHolder.tvMessage.setLineSpacing(4, 1.0f);
            } else if (holder instanceof ReceivedViewHolder) {
                ReceivedViewHolder receivedHolder = (ReceivedViewHolder) holder;
                receivedHolder.tvMessage.setText(item.message);
                receivedHolder.tvTime.setText(item.time);
                receivedHolder.tvMessage.setLineSpacing(4, 1.0f);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class SentViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTime;

            SentViewHolder(@NonNull View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tvMessage);
                tvTime = itemView.findViewById(R.id.tvTime);
            }
        }

        class ReceivedViewHolder extends RecyclerView.ViewHolder {
            TextView tvMessage, tvTime;

            ReceivedViewHolder(@NonNull View itemView) {
                super(itemView);
                tvMessage = itemView.findViewById(R.id.tvMessage);
                tvTime = itemView.findViewById(R.id.tvTime);
            }
        }
    }
}