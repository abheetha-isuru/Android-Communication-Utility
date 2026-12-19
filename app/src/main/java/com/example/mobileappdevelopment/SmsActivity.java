package com.example.mobileappdevelopment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.ContentObserver;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.provider.Telephony;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class SmsActivity extends AppCompatActivity {

    private RecyclerView rvChats;
    private LinearLayout btnNewChat;
    private ChatAdapter chatAdapter;
    private List<ChatItem> chatList = new ArrayList<>();
    private Map<Long, ChatItem> chatMap = new HashMap<>();
    private UnreadTracker unreadTracker;

    private static final int PERMISSION_REQUEST_CODE = 100;

    private static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_PHONE_NUMBERS
    };

    private ContentObserver smsObserver;

    private final ActivityResultLauncher<Intent> contactPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri contactUri = result.getData().getData();
                    if (contactUri != null) {
                        String[] projection = {
                                ContactsContract.Contacts._ID,
                                ContactsContract.Contacts.DISPLAY_NAME
                        };

                        Cursor cursor = getContentResolver().query(contactUri, projection, null, null, null);
                        if (cursor != null && cursor.moveToFirst()) {
                            int idIndex = cursor.getColumnIndex(ContactsContract.Contacts._ID);
                            int nameIndex = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME);

                            String contactId = cursor.getString(idIndex);
                            String contactName = cursor.getString(nameIndex);
                            cursor.close();

                            String[] phoneProjection = {ContactsContract.CommonDataKinds.Phone.NUMBER};
                            String selection = ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = ?";
                            String[] selectionArgs = {contactId};

                            Cursor phoneCursor = getContentResolver().query(
                                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                    phoneProjection,
                                    selection,
                                    selectionArgs,
                                    null
                            );

                            if (phoneCursor != null && phoneCursor.moveToFirst()) {
                                int numberIndex = phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                                String phoneNumber = phoneCursor.getString(numberIndex);
                                phoneCursor.close();

                                if (phoneNumber != null && !phoneNumber.isEmpty()) {
                                    Intent intent = new Intent(SmsActivity.this, ChatActivity.class);
                                    intent.putExtra("contact_name", contactName != null ? contactName : phoneNumber);
                                    intent.putExtra("phone_number", phoneNumber);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(SmsActivity.this, "No phone number found for this contact", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(SmsActivity.this, "No phone number found for this contact", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(SmsActivity.this, "Could not read contact", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);

        unreadTracker = new UnreadTracker(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvChats = findViewById(R.id.rvChats);
        btnNewChat = findViewById(R.id.btnNewChat);

        rvChats.setLayoutManager(new LinearLayoutManager(this));
        chatAdapter = new ChatAdapter(chatList, chat -> {
            Intent intent = new Intent(SmsActivity.this, ChatActivity.class);
            intent.putExtra("contact_name", chat.name);
            intent.putExtra("phone_number", chat.phoneNumber);
            startActivity(intent);
        });
        rvChats.setAdapter(chatAdapter);

        btnNewChat.setOnClickListener(v -> {
            if (hasAllPermissions()) {
                showContactPicker();
            } else {
                requestAllPermissions();
            }
        });

        setupSmsObserver();

        if (hasAllPermissions()) {
            loadChats();
        } else {
            requestAllPermissions();
        }
    }

    private void setupSmsObserver() {
        smsObserver = new ContentObserver(new Handler()) {
            @Override
            public void onChange(boolean selfChange, Uri uri) {
                super.onChange(selfChange, uri);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (hasAllPermissions()) {
                            markNewMessagesAsUnread();
                            loadChats();
                        }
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

    private void markNewMessagesAsUnread() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Cursor cursor = null;
        try {
            String[] projection = {"thread_id"};
            String selection = "read = 0 AND type = " + Telephony.TextBasedSmsColumns.MESSAGE_TYPE_INBOX;

            cursor = getContentResolver().query(
                    Uri.parse("content://sms/inbox"),
                    projection,
                    selection,
                    null,
                    "date DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int threadIdIndex = cursor.getColumnIndex("thread_id");
                long threadId = cursor.getLong(threadIdIndex);
                if (threadId > 0) {
                    unreadTracker.markAsUnread(threadId);
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
    }

    private boolean hasAllPermissions() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private void requestAllPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(permission);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsNeeded.toArray(new String[0]),
                    PERMISSION_REQUEST_CODE);
        }
    }

    private void showContactPicker() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Please grant contacts permission", Toast.LENGTH_SHORT).show();
            requestAllPermissions();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI);
        contactPickerLauncher.launch(intent);
    }

    private String getContactNameFromNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return phoneNumber;
        }

        try {
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));
            String[] projection = {ContactsContract.PhoneLookup.DISPLAY_NAME};

            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.DISPLAY_NAME);
                String name = cursor.getString(nameIndex);
                cursor.close();
                return name != null ? name : phoneNumber;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return phoneNumber;
    }

    private Uri getContactPhotoUri(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return null;
        }

        try {
            Uri uri = Uri.withAppendedPath(ContactsContract.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(phoneNumber));
            String[] projection = {
                    ContactsContract.PhoneLookup._ID,
                    ContactsContract.PhoneLookup.PHOTO_URI
            };

            Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int photoIndex = cursor.getColumnIndex(ContactsContract.PhoneLookup.PHOTO_URI);
                String photoUri = cursor.getString(photoIndex);
                cursor.close();

                if (photoUri != null) {
                    return Uri.parse(photoUri);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void loadChats() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        chatMap.clear();

        String[] projection = new String[]{
                "thread_id",
                "address",
                "body",
                "date",
                "type"
        };

        try {
            Cursor cursor = getContentResolver().query(
                    Uri.parse("content://sms/"),
                    projection,
                    null,
                    null,
                    "date DESC"
            );

            if (cursor != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());

                while (cursor.moveToNext()) {
                    int threadIdIndex = cursor.getColumnIndex("thread_id");
                    int addressIndex = cursor.getColumnIndex("address");
                    int bodyIndex = cursor.getColumnIndex("body");
                    int dateIndex = cursor.getColumnIndex("date");

                    long threadId = cursor.getLong(threadIdIndex);
                    String address = cursor.getString(addressIndex);
                    String body = cursor.getString(bodyIndex);
                    long date = cursor.getLong(dateIndex);

                    if (address != null && !address.isEmpty()) {
                        boolean isUnread = unreadTracker.isUnread(threadId);
                        int unreadCount = isUnread ? 1 : 0;

                        if (!chatMap.containsKey(threadId)) {
                            String contactName = getContactNameFromNumber(address);
                            Uri photoUri = getContactPhotoUri(address);

                            ChatItem chat = new ChatItem(
                                    address,
                                    contactName != null ? contactName : address,
                                    body != null ? body : "",
                                    sdf.format(new Date(date)),
                                    photoUri,
                                    date,
                                    unreadCount,
                                    isUnread,
                                    threadId
                            );
                            chatMap.put(threadId, chat);
                        } else {
                            ChatItem existing = chatMap.get(threadId);
                            if (date > existing.lastMessageTime) {
                                existing.lastMessage = body != null ? body : "";
                                existing.time = sdf.format(new Date(date));
                                existing.lastMessageTime = date;
                            }
                            existing.isUnread = unreadTracker.isUnread(threadId);
                            existing.unreadCount = existing.isUnread ? 1 : 0;
                        }
                    }
                }
                cursor.close();
            }

        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to read SMS", Toast.LENGTH_SHORT).show();
            return;
        } catch (Exception e) {
            e.printStackTrace();
        }

        chatList.clear();
        chatList.addAll(chatMap.values());

        Collections.sort(chatList, new Comparator<ChatItem>() {
            @Override
            public int compare(ChatItem o1, ChatItem o2) {
                return Long.compare(o2.lastMessageTime, o1.lastMessageTime);
            }
        });

        chatAdapter.notifyDataSetChanged();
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
                Toast.makeText(this, "SMS permissions granted!", Toast.LENGTH_SHORT).show();
                loadChats();
            } else {
                Toast.makeText(this, "SMS permissions required. Opening Settings...", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasAllPermissions()) {
            loadChats();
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

    public static class ChatItem {
        public String phoneNumber;
        public String name;
        public String lastMessage;
        public String time;
        public Uri photoUri;
        public long lastMessageTime;
        public int unreadCount;
        public boolean isUnread;
        public long threadId;

        public ChatItem(String phoneNumber, String name, String lastMessage, String time, Uri photoUri, long lastMessageTime, int unreadCount, boolean isUnread, long threadId) {
            this.phoneNumber = phoneNumber;
            this.name = name;
            this.lastMessage = lastMessage;
            this.time = time;
            this.photoUri = photoUri;
            this.lastMessageTime = lastMessageTime;
            this.unreadCount = unreadCount;
            this.isUnread = isUnread;
            this.threadId = threadId;
        }
    }

    private static class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

        private final List<ChatItem> items;
        private final OnChatClickListener listener;

        interface OnChatClickListener {
            void onChatClick(ChatItem chat);
        }

        ChatAdapter(List<ChatItem> items, OnChatClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ChatItem item = items.get(position);

            holder.tvChatName.setText(item.name != null ? item.name : item.phoneNumber);

            String messagePreview = item.lastMessage != null && !item.lastMessage.isEmpty() ? item.lastMessage : "No messages yet";
            holder.tvChatLastMessage.setText(messagePreview);

            holder.tvChatTime.setText(item.time != null ? item.time : "");

            if (item.photoUri != null) {
                holder.ivChatAvatar.setImageURI(item.photoUri);
                holder.ivChatAvatar.setVisibility(View.VISIBLE);
                holder.tvChatAvatar.setVisibility(View.GONE);
            } else {
                String firstChar = item.name != null && !item.name.isEmpty() ?
                        String.valueOf(item.name.charAt(0)).toUpperCase() : "?";
                holder.tvChatAvatar.setText(firstChar);
                holder.tvChatAvatar.setVisibility(View.VISIBLE);
                holder.ivChatAvatar.setVisibility(View.GONE);
            }

            if (item.isUnread && item.unreadCount > 0) {
                holder.tvUnreadCount.setVisibility(View.VISIBLE);
                holder.tvUnreadCount.setText(String.valueOf(item.unreadCount));
                holder.cardView.setCardBackgroundColor(0xFF1E3A5F);
                holder.tvChatName.setTextColor(0xFFFFFFFF);
                holder.tvChatLastMessage.setTextColor(0xFFFFFFFF);
            } else {
                holder.tvUnreadCount.setVisibility(View.GONE);
                holder.cardView.setCardBackgroundColor(0xFF1E293B);
                holder.tvChatName.setTextColor(0xFFFFFFFF);
                holder.tvChatLastMessage.setTextColor(0xFF94A3B8);
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onChatClick(item);
                }
            });
        }

        @Override
        public int getItemCount() {
            return items != null ? items.size() : 0;
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvChatName, tvChatLastMessage, tvChatTime, tvChatAvatar, tvUnreadCount;
            ImageView ivChatAvatar;
            CardView cardView;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                cardView = (CardView) itemView;
                tvChatName = itemView.findViewById(R.id.tvChatName);
                tvChatLastMessage = itemView.findViewById(R.id.tvChatLastMessage);
                tvChatTime = itemView.findViewById(R.id.tvChatTime);
                tvChatAvatar = itemView.findViewById(R.id.tvChatAvatar);
                ivChatAvatar = itemView.findViewById(R.id.ivChatAvatar);
                tvUnreadCount = itemView.findViewById(R.id.tvUnreadCount);
            }
        }
    }
}