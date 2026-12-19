package com.example.mobileappdevelopment;

import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AIChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private LinearLayout btnSend;
    private LinearLayout llLoading;
    private LinearLayout inputContainer;

    private ChatMessageAdapter adapter;
    private List<ChatMessage> messageList = new ArrayList<>();

    private UserDatabase userDatabase;
    private int currentUserId = -1;
    private String userEmail;

    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String CHAT_TYPE = "ai";   // ← UNIQUE TYPE

    // ZHIPU AI API
    private static final String API_KEY = "YOUR_ZHIPU_API_KEY";
    private static final String API_URL = "https://open.bigmodel.cn/api/paas/v4/chat/completions";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    private boolean isKeyboardVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        llLoading = findViewById(R.id.llLoading);
        inputContainer = findViewById(R.id.inputContainer);

        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatMessageAdapter(messageList);
        rvMessages.setAdapter(adapter);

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

        userDatabase = UserDatabase.getInstance(this);
        loadUserAndChat();

        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });

        btnSend.setOnClickListener(v -> sendMessage());

        setupKeyboardListener();
    }

    private void setupKeyboardListener() {
        final View rootView = findViewById(android.R.id.content);
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                rootView.getWindowVisibleDisplayFrame(r);
                int screenHeight = rootView.getRootView().getHeight();
                int keypadHeight = screenHeight - r.bottom;

                boolean isOpen = keypadHeight > screenHeight * 0.15;

                if (isOpen) {
                    inputContainer.setTranslationY(-keypadHeight);
                    isKeyboardVisible = true;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> scrollToBottom(), 200);
                } else {
                    if (isKeyboardVisible) {
                        inputContainer.setTranslationY(0);
                        isKeyboardVisible = false;
                    }
                }
            }
        });
    }

    private void loadUserAndChat() {
        executorService.execute(() -> {
            try {
                User user = userDatabase.userDao().getUserByEmail(userEmail);
                runOnUiThread(() -> {
                    if (user != null) {
                        currentUserId = user.getId();
                        loadChatHistory();
                    } else {
                        Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void loadChatHistory() {
        if (userDatabase == null || currentUserId == -1) return;

        executorService.execute(() -> {
            try {
                List<ChatMessage> logs = userDatabase.chatMessageDao()
                        .getMessagesByUserAndType(currentUserId, CHAT_TYPE);

                try {
                    userDatabase.chatMessageDao().markAllBotMessagesAsRead(currentUserId, CHAT_TYPE);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                runOnUiThread(() -> {
                    messageList.clear();
                    if (logs != null && !logs.isEmpty()) {
                        messageList.addAll(logs);
                    } else {
                        addWelcomeMessage();
                    }
                    adapter.notifyDataSetChanged();
                    scrollToBottom();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (messageList.isEmpty()) {
                        addWelcomeMessage();
                    }
                });
            }
        });
    }

    private void addWelcomeMessage() {
        String welcome = "👋 Hello! I'm your AI support assistant. How can I help you today?";
        saveMessage(welcome, false);
        addMessageToUI(welcome, false);
    }

    private void sendMessage() {
        String message = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        etMessage.setText("");
        saveMessage(message, true);
        addMessageToUI(message, true);
        showLoading(true);

        callAI(message);
    }

    private void callAI(String userMessage) {
        executorService.execute(() -> {
            try {
                Log.d("AIChat", "🚀 Calling ZHIPU AI API...");

                JSONObject json = new JSONObject();
                json.put("model", "glm-4-flash");

                JSONArray messagesArray = new JSONArray();

                JSONObject systemMsg = new JSONObject();
                systemMsg.put("role", "system");
                systemMsg.put("content", "You are a helpful customer support assistant. ALWAYS respond in English. Be friendly, concise, and helpful.");
                messagesArray.put(systemMsg);

                String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String userMessageWithDate = "Today is " + currentDate + ". " + userMessage;

                JSONObject userMsg = new JSONObject();
                userMsg.put("role", "user");
                userMsg.put("content", userMessageWithDate);
                messagesArray.put(userMsg);

                json.put("messages", messagesArray);
                json.put("max_tokens", 500);
                json.put("temperature", 0.7);

                RequestBody body = RequestBody.create(json.toString(), JSON);

                Request request = new Request.Builder()
                        .url(API_URL)
                        .post(body)
                        .addHeader("Authorization", "Bearer " + API_KEY)
                        .addHeader("Content-Type", "application/json")
                        .build();

                Response response = client.newCall(request).execute();

                int responseCode = response.code();
                String responseBody = response.body() != null ? response.body().string() : "No response body";
                Log.d("AIChat", "📥 Response code: " + responseCode);

                if (response.isSuccessful()) {
                    String aiReply = parseAIResponse(responseBody);
                    if (aiReply != null && !aiReply.isEmpty()) {
                        runOnUiThread(() -> {
                            showLoading(false);
                            saveMessage(aiReply, false);
                            addMessageToUI(aiReply, false);
                            Toast.makeText(AIChatActivity.this, "✅ AI responded!", Toast.LENGTH_SHORT).show();
                        });
                        return;
                    }
                }

                runOnUiThread(() -> {
                    showLoading(false);
                    String msg = "⚠️ AI service error: " + responseCode;
                    saveMessage(msg, false);
                    addMessageToUI(msg, false);
                });

            } catch (Exception e) {
                Log.e("AIChat", "❌ Exception: " + e.getMessage(), e);
                runOnUiThread(() -> {
                    showLoading(false);
                    String msg = "⚠️ Error: " + e.getMessage();
                    saveMessage(msg, false);
                    addMessageToUI(msg, false);
                });
            }
        });
    }

    private String parseAIResponse(String jsonResponse) {
        try {
            JSONObject obj = new JSONObject(jsonResponse);

            if (obj.has("choices")) {
                JSONArray choices = obj.getJSONArray("choices");
                if (choices != null && choices.length() > 0) {
                    JSONObject choice = choices.getJSONObject(0);
                    if (choice.has("message")) {
                        JSONObject message = choice.getJSONObject("message");
                        if (message.has("content")) {
                            return message.getString("content").trim();
                        }
                    }
                }
            }

            if (obj.has("error")) {
                JSONObject error = obj.getJSONObject("error");
                String errorMsg = error.optString("message", "Unknown API error");
                Log.e("AIChat", "API returned error: " + errorMsg);
                return null;
            }

            return null;
        } catch (Exception e) {
            Log.e("AIChat", "Parse error: " + e.getMessage(), e);
            return null;
        }
    }

    private void saveMessage(String message, boolean isFromUser) {
        if (userDatabase == null || currentUserId == -1) return;

        executorService.execute(() -> {
            try {
                String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());
                ChatMessage chatMessage = new ChatMessage(
                        currentUserId,
                        message,
                        isFromUser,
                        timestamp,
                        true,
                        CHAT_TYPE   // ← SAVE WITH TYPE "ai"
                );
                userDatabase.chatMessageDao().insertMessage(chatMessage);
            } catch (Exception e) {
                Log.e("AIChat", "Save error: " + e.getMessage());
            }
        });
    }

    private void addMessageToUI(String message, boolean isFromUser) {
        String timestamp = new SimpleDateFormat("h:mm a", Locale.getDefault())
                .format(new Date());
        ChatMessage chatMessage = new ChatMessage(
                currentUserId,
                message,
                isFromUser,
                timestamp,
                true,
                CHAT_TYPE
        );
        messageList.add(chatMessage);
        adapter.notifyItemInserted(messageList.size() - 1);
        scrollToBottom();
    }

    private void showLoading(boolean show) {
        llLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!show);
        etMessage.setEnabled(!show);
        if (show) {
            scrollToBottom();
        }
    }

    private void scrollToBottom() {
        if (!messageList.isEmpty()) {
            rvMessages.smoothScrollToPosition(messageList.size() - 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadChatHistory();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}