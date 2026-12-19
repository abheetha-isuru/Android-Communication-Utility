package com.example.mobileappdevelopment;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class EmailActivity extends AppCompatActivity {

    private EditText etTo, etCc, etBcc, etSubject, etMessage;
    private TextView btnSend;
    private LinearLayout llCc, llBcc;
    private TextView btnAddCc, btnAddBcc, btnAddAttachment, tvDraftInfo, tvSendingStatus;
    private ProgressBar progressBar;
    private RecyclerView rvAttachments;

    private List<AttachmentItem> attachments = new ArrayList<>();
    private AttachmentAdapter attachmentAdapter;
    private SharedPreferences draftPrefs;
    private boolean hasChanges = false;
    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_form);

        initViews();
        setupFilePicker();
        setupTextWatchers();
        setupClickListeners();
        loadDraft();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etTo = findViewById(R.id.etTo);
        etSubject = findViewById(R.id.etSubject);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnAddCc = findViewById(R.id.btnAddCc);
        btnAddBcc = findViewById(R.id.btnAddBcc);
        btnAddAttachment = findViewById(R.id.btnAddAttachment);
        tvDraftInfo = findViewById(R.id.tvDraftInfo);
        tvSendingStatus = findViewById(R.id.tvSendingStatus);
        progressBar = findViewById(R.id.progressBar);
        rvAttachments = findViewById(R.id.rvAttachments);

        llCc = findViewById(R.id.llCc);
        llBcc = findViewById(R.id.llBcc);
        etCc = findViewById(R.id.etCc);
        etBcc = findViewById(R.id.etBcc);

        tvSendingStatus.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);

        draftPrefs = getSharedPreferences("email_drafts", MODE_PRIVATE);

        attachmentAdapter = new AttachmentAdapter(attachments, position -> {
            attachments.remove(position);
            attachmentAdapter.notifyItemRemoved(position);
            hasChanges = true;
        });

        rvAttachments.setLayoutManager(new LinearLayoutManager(this));
        rvAttachments.setAdapter(attachmentAdapter);
    }

    private void setupFilePicker() {
        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetMultipleContents(),
                uris -> {
                    if (uris != null && !uris.isEmpty()) {
                        for (Uri uri : uris) {
                            String fileName = getFileNameFromUri(uri);
                            attachments.add(new AttachmentItem(uri, fileName));
                        }
                        attachmentAdapter.notifyDataSetChanged();
                        hasChanges = true;
                        Toast.makeText(this, uris.size() + " attachment(s) added", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void setupTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasChanges = true;
            }
            @Override public void afterTextChanged(Editable s) {}
        };

        etTo.addTextChangedListener(watcher);
        etSubject.addTextChangedListener(watcher);
        etMessage.addTextChangedListener(watcher);
    }

    private void setupClickListeners() {
        btnSend.setOnClickListener(v -> sendEmail());

        btnAddCc.setOnClickListener(v -> {
            llCc.setVisibility(View.VISIBLE);
            btnAddCc.setVisibility(View.GONE);
            hasChanges = true;
        });

        btnAddBcc.setOnClickListener(v -> {
            llBcc.setVisibility(View.VISIBLE);
            btnAddBcc.setVisibility(View.GONE);
            hasChanges = true;
        });

        btnAddAttachment.setOnClickListener(v -> {
            filePickerLauncher.launch("*/*");
        });
    }

    private void sendEmail() {
        if (!validateForm()) {
            return;
        }

        String to = etTo.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String message = etMessage.getText().toString().trim();
        String cc = etCc.getText().toString().trim();
        String bcc = etBcc.getText().toString().trim();

        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{to});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, message);

        if (!TextUtils.isEmpty(cc)) {
            emailIntent.putExtra(Intent.EXTRA_CC, new String[]{cc});
        }
        if (!TextUtils.isEmpty(bcc)) {
            emailIntent.putExtra(Intent.EXTRA_BCC, new String[]{bcc});
        }

        try {
            startActivity(Intent.createChooser(emailIntent, "Send email using..."));
        } catch (android.content.ActivityNotFoundException ex) {
            Toast.makeText(this, "No email app installed", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateForm() {
        String to = etTo.getText().toString().trim();

        if (TextUtils.isEmpty(to)) {
            etTo.setError("Recipient required");
            etTo.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(to).matches()) {
            etTo.setError("Invalid email address");
            etTo.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etSubject.getText().toString().trim())) {
            etSubject.setError("Subject required");
            etSubject.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etMessage.getText().toString().trim())) {
            etMessage.setError("Message cannot be empty");
            etMessage.requestFocus();
            return false;
        }

        return true;
    }

    private void saveDraft() {
        SharedPreferences.Editor editor = draftPrefs.edit();
        editor.putString("draft_to", etTo.getText().toString());
        editor.putString("draft_subject", etSubject.getText().toString());
        editor.putString("draft_message", etMessage.getText().toString());
        editor.putString("draft_cc", etCc.getText().toString());
        editor.putString("draft_bcc", etBcc.getText().toString());
        editor.putBoolean("draft_cc_visible", llCc.getVisibility() == View.VISIBLE);
        editor.putBoolean("draft_bcc_visible", llBcc.getVisibility() == View.VISIBLE);
        editor.apply();

        String time = new java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(new java.util.Date());
        tvDraftInfo.setText("Draft saved at " + time);
        tvDraftInfo.setVisibility(View.VISIBLE);
        hasChanges = false;

        Toast.makeText(this, "Draft saved", Toast.LENGTH_SHORT).show();
    }

    private void loadDraft() {
        String to = draftPrefs.getString("draft_to", "");
        if (!TextUtils.isEmpty(to)) {
            etTo.setText(to);
            etSubject.setText(draftPrefs.getString("draft_subject", ""));
            etMessage.setText(draftPrefs.getString("draft_message", ""));

            if (draftPrefs.getBoolean("draft_cc_visible", false)) {
                llCc.setVisibility(View.VISIBLE);
                btnAddCc.setVisibility(View.GONE);
                etCc.setText(draftPrefs.getString("draft_cc", ""));
            }
            if (draftPrefs.getBoolean("draft_bcc_visible", false)) {
                llBcc.setVisibility(View.VISIBLE);
                btnAddBcc.setVisibility(View.GONE);
                etBcc.setText(draftPrefs.getString("draft_bcc", ""));
            }

            tvDraftInfo.setVisibility(View.VISIBLE);
            hasChanges = false;
        }
    }

    private void clearDraft() {
        draftPrefs.edit().clear().apply();
        tvDraftInfo.setVisibility(View.GONE);
    }

    private void closeWithConfirmation() {
        if (hasChanges) {
            new AlertDialog.Builder(this)
                    .setTitle("Discard email?")
                    .setMessage("You have unsaved changes. Do you want to save as draft?")
                    .setPositiveButton("Save draft", (dialog, which) -> {
                        saveDraft();
                        finish();
                    })
                    .setNegativeButton("Discard", (dialog, which) -> finish())
                    .setNeutralButton("Cancel", null)
                    .show();
        } else {
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        if (hasChanges) {
            new AlertDialog.Builder(this)
                    .setTitle("Discard email?")
                    .setMessage("You have unsaved changes. Do you want to save as draft?")
                    .setPositiveButton("Save draft", (dialog, which) -> {
                        saveDraft();
                        super.onBackPressed();
                    })
                    .setNegativeButton("Discard", (dialog, which) -> {
                        super.onBackPressed();
                    })
                    .setNeutralButton("Cancel", null)
                    .show();
        } else {
            super.onBackPressed();
        }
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

    private static class AttachmentItem {
        Uri uri;
        String name;
        AttachmentItem(Uri uri, String name) {
            this.uri = uri;
            this.name = name;
        }
    }

    private class AttachmentAdapter extends RecyclerView.Adapter<AttachmentAdapter.ViewHolder> {

        private List<AttachmentItem> items;
        private OnRemoveClickListener removeListener;

        interface OnRemoveClickListener {
            void onRemove(int position);
        }

        AttachmentAdapter(List<AttachmentItem> items, OnRemoveClickListener listener) {
            this.items = items;
            this.removeListener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attachment, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AttachmentItem item = items.get(position);
            holder.tvName.setText(item.name);
            holder.btnRemove.setOnClickListener(v -> removeListener.onRemove(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, btnRemove;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvAttachmentName);
                btnRemove = itemView.findViewById(R.id.btnRemoveAttachment);
            }
        }
    }
}