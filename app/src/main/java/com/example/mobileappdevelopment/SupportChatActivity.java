package com.example.mobileappdevelopment;

import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SupportChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private LinearLayout btnSend;
    private LinearLayout llLoading;
    private LinearLayout inputContainer;

    private TextView btnQuickAccount, btnQuickProfile, btnQuickCamera, btnQuickCall;
    private TextView btnQuickSms, btnQuickLogin, btnQuickContact;

    private ChatMessageAdapter adapter;
    private List<ChatMessage> messageList = new ArrayList<>();

    private UserDatabase userDatabase;
    private int currentUserId = -1;
    private String userEmail;
    private String userName = "User";

    private ExecutorService executorService = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final String CHAT_TYPE = "support";   // ← UNIQUE TYPE

    private boolean isKeyboardVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support_chat);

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

        btnQuickAccount = findViewById(R.id.btnQuickAccount);
        btnQuickProfile = findViewById(R.id.btnQuickProfile);
        btnQuickCamera = findViewById(R.id.btnQuickCamera);
        btnQuickCall = findViewById(R.id.btnQuickCall);
        btnQuickSms = findViewById(R.id.btnQuickSms);
        btnQuickLogin = findViewById(R.id.btnQuickLogin);
        btnQuickContact = findViewById(R.id.btnQuickContact);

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
                sendMessage(etMessage.getText().toString().trim());
                return true;
            }
            return false;
        });

        btnSend.setOnClickListener(v -> sendMessage(etMessage.getText().toString().trim()));

        btnQuickAccount.setOnClickListener(v -> sendQuickReply("How do I create an account?"));
        btnQuickProfile.setOnClickListener(v -> sendQuickReply("How do I edit my profile?"));
        btnQuickCamera.setOnClickListener(v -> sendQuickReply("How does the camera work?"));
        btnQuickCall.setOnClickListener(v -> sendQuickReply("How do I make a phone call?"));
        btnQuickSms.setOnClickListener(v -> sendQuickReply("How does SMS verification work?"));
        btnQuickLogin.setOnClickListener(v -> sendQuickReply("I'm having trouble logging in."));
        btnQuickContact.setOnClickListener(v -> sendQuickReply("How can I contact the developers?"));

        setupKeyboardListener();
    }

    private void sendQuickReply(String message) {
        etMessage.setText(message);
        sendMessage(message);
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
                        userName = user.getUsername() != null ? user.getUsername() : "User";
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
        String welcome = "👋 Welcome to Support!\n\n" +
                "Select a topic below or type your question:\n\n" +
                "• 📝 Account & Registration\n" +
                "• 👤 Profile & Edit\n" +
                "• 📸 Camera & Image Editor\n" +
                "• 📞 Phone Calls\n" +
                "• 📱 SMS Verification\n" +
                "• 🔐 Login Issues\n" +
                "• 📧 Contact Us";
        saveMessage(welcome, false);
        addMessageToUI(welcome, false);
    }

    private void sendMessage(String userMessage) {
        if (TextUtils.isEmpty(userMessage)) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUserId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        etMessage.setText("");
        saveMessage(userMessage, true);
        addMessageToUI(userMessage, true);
        showLoading(true);

        mainHandler.postDelayed(() -> {
            showLoading(false);
            String reply = generateResponse(userMessage);
            saveMessage(reply, false);
            addMessageToUI(reply, false);
        }, 600);
    }

    private String generateResponse(String userMessage) {
        String msg = userMessage.toLowerCase().trim();

        if (msg.matches(".*\\b(create account|sign up|register|how to register|new account)\\b.*")) {
            return "📝 **How to Create an Account:**\n\n" +
                    "1. Tap 'Sign Up' on the login screen\n" +
                    "2. Fill in: Full Name, Username, DOB, Gender, Country, Mobile, Email, Address, Zip Code\n" +
                    "3. Password (min 8 chars, letters+numbers), Confirm Password\n" +
                    "4. Upload profile picture (JPG/PNG, max 5MB)\n" +
                    "5. Tap 'Create Account'\n\n" +
                    "You'll get an SMS verification code to confirm your phone.";
        }
        else if (msg.matches(".*\\b(edit profile|update profile|change photo|change name|change email|change password|profile)\\b.*")) {
            return "👤 **How to Edit Your Profile:**\n\n" +
                    "1. Go to Profile → Edit Profile (from the drawer)\n" +
                    "2. Update: Full Name, Mobile, Email, Gender, Country, Profile Picture\n" +
                    "3. Tap 'Save Changes'\n" +
                    "4. Enter your password to confirm.\n\n" +
                    "Your profile updates immediately across the app.";
        }
        else if (msg.matches(".*\\b(camera|photo|image|take picture|edit image|upload photo|crop|filter)\\b.*")) {
            return "📸 **Camera & Image Editor:**\n\n" +
                    "**Camera:**\n" +
                    "• Tap 'Camera' from the drawer to open\n" +
                    "• Grant permission, tap capture button\n" +
                    "• Photos saved to gallery\n\n" +
                    "**Image Editor:**\n" +
                    "• Tap 'Image Editor' from the drawer\n" +
                    "• Select image from Gallery or Camera\n" +
                    "• Apply filters: Grayscale, Red, Green, Blue\n" +
                    "• Adjust: Brightness, Contrast, Saturation\n" +
                    "• Crop and save\n\n" +
                    "You can set edited images as profile picture.";
        }
        else if (msg.matches(".*\\b(call|phone|dial|make call|phone number)\\b.*")) {
            return "📞 **Phone Call Features:**\n\n" +
                    "1. Tap 'Phone Call' from the drawer\n" +
                    "2. Enter a phone number with country code\n" +
                    "3. Quick Dial: 911 (Emergency), Support, Demo\n" +
                    "4. Tap 'Call Now'\n\n" +
                    "**Call History:**\n" +
                    "• All calls are logged\n" +
                    "• Filter by All/Received/Outgoing/Missed\n" +
                    "• Contact names shown if saved in your phone.";
        }
        else if (msg.matches(".*\\b(sms|verification|verify|code|otp|confirm phone)\\b.*")) {
            return "📱 **SMS Verification:**\n\n" +
                    "When you register or log in:\n" +
                    "1. A 4-digit code is generated and shown on screen\n" +
                    "2. Enter the code\n" +
                    "3. Code expires after 60 seconds\n" +
                    "4. Tap 'Resend' for a new code\n\n" +
                    "After verification, your account status is updated.\n" +
                    "(In production, the code is sent via SMS.)";
        }
        else if (msg.matches(".*\\b(login|sign in|log in|forgot password|can't login|cannot login|password reset)\\b.*")) {
            return "🔐 **Login Issues:**\n\n" +
                    "**Forgot Password?**\n" +
                    "• Contact support to reset your password.\n\n" +
                    "**Can't Login? Try:**\n" +
                    "1. Use the correct email and password (case sensitive)\n" +
                    "2. Enter the 4-digit verification code if prompted\n" +
                    "3. Check internet connection\n" +
                    "4. If not registered, tap 'Sign Up'.\n\n" +
                    "Still having trouble? Contact support.";
        }
        else if (msg.matches(".*\\b(contact|email|phone number|support|developer|reach|how to contact)\\b.*")) {
            return "📧 **Contact the Team:**\n\n" +
                    "📧 Email: support@mobileappdevelopment.com\n" +
                    "📞 Phone: +1-800-123-4567\n" +
                    "⏰ Hours: 9 AM - 6 PM EST, Mon-Fri\n\n" +
                    "You're already in the support chat! 😊\n" +
                    "Just type your question and I'll help.\n\n" +
                    "**Send Email from App:**\n" +
                    "1. Profile → Email\n" +
                    "2. Fill recipient, subject, message\n" +
                    "3. Add attachments if needed\n" +
                    "4. Tap 'Send' to open your email app.";
        }
        else if (msg.matches(".*\\b(help|support|assist|help me|what can you do)\\b.*")) {
            return "🛠️ **How Can I Help You?**\n\n" +
                    "I can assist with:\n" +
                    "📝 Account & Registration\n" +
                    "👤 Profile & Edit\n" +
                    "📸 Camera & Image Editor\n" +
                    "📞 Phone Calls\n" +
                    "📱 SMS Verification\n" +
                    "🔐 Login Issues\n" +
                    "📧 Contact Us\n\n" +
                    "You can also tap one of the quick reply buttons below!";
        }
        else if (msg.matches(".*\\b(thank|thanks|appreciate|grateful|goodbye|bye)\\b.*")) {
            return "You're welcome! 😊\n\n" +
                    "Is there anything else I can help with?\n" +
                    "If not, have a great day! 👋";
        }
        else {
            return "I understand you're asking about: \"" + userMessage + "\"\n\n" +
                    "Here's what I can help with:\n\n" +
                    "📝 Account & Registration\n" +
                    "👤 Profile & Edit\n" +
                    "📸 Camera & Image Editor\n" +
                    "📞 Phone Calls\n" +
                    "📱 SMS Verification\n" +
                    "🔐 Login Issues\n" +
                    "📧 Contact Us\n\n" +
                    "Please rephrase or select a topic above.\n" +
                    "You can also tap one of the quick reply buttons below!";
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
                        CHAT_TYPE   // ← SAVE WITH TYPE "support"
                );
                userDatabase.chatMessageDao().insertMessage(chatMessage);
            } catch (Exception e) {
                e.printStackTrace();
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