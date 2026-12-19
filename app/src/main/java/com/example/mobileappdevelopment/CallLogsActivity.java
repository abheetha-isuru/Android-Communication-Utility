package com.example.mobileappdevelopment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CallLogsActivity extends AppCompatActivity {

    private RecyclerView rvCallLogs;
    private LinearLayout llEmpty;
    private UserDatabase userDatabase;
    private int currentUserId;
    private CallLogAdapter adapter;
    private List<CallLog> callLogList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_logs);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvCallLogs = findViewById(R.id.rvCallLogs);
        llEmpty = findViewById(R.id.llEmpty);

        String userEmail = getIntent().getStringExtra("user_email");
        if (userEmail == null) {
            userEmail = getSharedPreferences("session", MODE_PRIVATE).getString("user_email", null);
        }

        try {
            userDatabase = UserDatabase.getInstance(this);
            if (userEmail != null && userDatabase != null) {
                User user = userDatabase.userDao().getUserByEmail(userEmail);
                if (user != null) {
                    currentUserId = user.getId();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        rvCallLogs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CallLogAdapter(callLogList);
        rvCallLogs.setAdapter(adapter);

        loadCallLogs();
    }

    private void loadCallLogs() {
        if (userDatabase == null || currentUserId == 0) {
            llEmpty.setVisibility(View.VISIBLE);
            rvCallLogs.setVisibility(View.GONE);
            return;
        }

        new Thread(() -> {
            try {
                List<CallLog> logs = userDatabase.callLogDao().getCallLogsByUser(currentUserId);

                runOnUiThread(() -> {
                    if (logs == null || logs.isEmpty()) {
                        llEmpty.setVisibility(View.VISIBLE);
                        rvCallLogs.setVisibility(View.GONE);
                    } else {
                        llEmpty.setVisibility(View.GONE);
                        rvCallLogs.setVisibility(View.VISIBLE);
                        callLogList.clear();
                        callLogList.addAll(logs);
                        adapter.notifyDataSetChanged();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    llEmpty.setVisibility(View.VISIBLE);
                    rvCallLogs.setVisibility(View.GONE);
                });
            }
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private class CallLogAdapter extends RecyclerView.Adapter<CallLogAdapter.ViewHolder> {

        private List<CallLog> items;

        public CallLogAdapter(List<CallLog> items) {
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
            CallLog log = items.get(position);

            holder.tvNumber.setText(log.getRecipientNumber());
            holder.tvStatus.setText(log.getCallStatus());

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

            ViewHolder(View itemView) {
                super(itemView);
                tvNumber = itemView.findViewById(R.id.tvNumber);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                tvTime = itemView.findViewById(R.id.tvTime);
            }
        }
    }
}