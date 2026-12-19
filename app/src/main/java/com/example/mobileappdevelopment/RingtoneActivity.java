package com.example.mobileappdevelopment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

public class RingtoneActivity extends AppCompatActivity {

    private RecyclerView rvRingtones;
    private TabLayout tabLayout;
    private RingtoneAdapter adapter;
    private List<RingtoneItem> ringtoneList = new ArrayList<>();
    private List<RingtoneItem> notificationList = new ArrayList<>();
    private MediaPlayer mediaPlayer;
    private int currentlyPlayingPosition = -1;

    private static final int PERMISSION_REQUEST_CODE = 300;
    private static final int WRITE_SETTINGS_REQUEST_CODE = 301;

    private boolean isDestroyed = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ringtone);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvRingtones = findViewById(R.id.rvRingtones);
        tabLayout = findViewById(R.id.tabLayout);

        rvRingtones.setLayoutManager(new LinearLayoutManager(this));

        // Add tabs
        TabLayout.Tab ringtoneTab = tabLayout.newTab().setText("Ringtones");
        TabLayout.Tab notificationTab = tabLayout.newTab().setText("Notifications");
        tabLayout.addTab(ringtoneTab);
        tabLayout.addTab(notificationTab);
        tabLayout.setTabGravity(TabLayout.GRAVITY_FILL);

        checkAndRequestPermissions();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                loadList(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadRingtones();
    }

    private void checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> permissionsNeeded = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                permissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (!permissionsNeeded.isEmpty()) {
                ActivityCompat.requestPermissions(this,
                        permissionsNeeded.toArray(new String[0]),
                        PERMISSION_REQUEST_CODE);
            }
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
                loadRingtones();
            } else {
                Toast.makeText(this, "Storage permission required to access ringtones", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }

    private void loadRingtones() {
        if (isDestroyed) return;

        ringtoneList.clear();
        notificationList.clear();

        Cursor cursor = null;
        Cursor notifCursor = null;

        try {
            // Load ringtones
            RingtoneManager ringtoneManager = new RingtoneManager(this);
            ringtoneManager.setType(RingtoneManager.TYPE_RINGTONE);
            cursor = ringtoneManager.getCursor();

            if (cursor != null && cursor.getCount() > 0) {
                while (cursor.moveToNext()) {
                    String title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX);
                    Uri uri = ringtoneManager.getRingtoneUri(cursor.getPosition());
                    boolean isDefault = cursor.getPosition() == 0;
                    ringtoneList.add(new RingtoneItem(title, uri.toString(), isDefault));
                }
            }

            // Load notification sounds
            RingtoneManager notificationManager = new RingtoneManager(this);
            notificationManager.setType(RingtoneManager.TYPE_NOTIFICATION);
            notifCursor = notificationManager.getCursor();

            if (notifCursor != null && notifCursor.getCount() > 0) {
                while (notifCursor.moveToNext()) {
                    String title = notifCursor.getString(RingtoneManager.TITLE_COLUMN_INDEX);
                    Uri uri = notificationManager.getRingtoneUri(notifCursor.getPosition());
                    notificationList.add(new RingtoneItem(title, uri.toString(), false));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (notifCursor != null && !notifCursor.isClosed()) {
                notifCursor.close();
            }
        }

        // Load default tab (0 = Ringtones)
        loadList(0);
    }

    private void loadList(int position) {
        if (position == 0) {
            if (adapter == null) {
                adapter = new RingtoneAdapter(ringtoneList);
                rvRingtones.setAdapter(adapter);
            } else {
                adapter.updateList(ringtoneList);
            }
            if (ringtoneList.isEmpty()) {
                Toast.makeText(this, "No ringtones found", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (adapter == null) {
                adapter = new RingtoneAdapter(notificationList);
                rvRingtones.setAdapter(adapter);
            } else {
                adapter.updateList(notificationList);
            }
            if (notificationList.isEmpty()) {
                Toast.makeText(this, "No notification sounds found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void togglePlayPause(int position) {
        if (isDestroyed || position < 0) return;

        // Get the current list based on selected tab
        List<RingtoneItem> currentList = (tabLayout.getSelectedTabPosition() == 0) ? ringtoneList : notificationList;
        if (position >= currentList.size()) return;

        RingtoneItem item = currentList.get(position);

        if (currentlyPlayingPosition == position && mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            adapter.updatePlayState(position, false);
            currentlyPlayingPosition = -1;
            return;
        }

        releaseMediaPlayer();

        try {
            Uri uri = Uri.parse(item.uri);
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(this, uri);
            mediaPlayer.prepare();
            mediaPlayer.start();
            currentlyPlayingPosition = position;
            adapter.updatePlayState(position, true);

            mediaPlayer.setOnCompletionListener(mp -> {
                releaseMediaPlayer();
                if (!isDestroyed && adapter != null) {
                    adapter.updatePlayState(position, false);
                }
                currentlyPlayingPosition = -1;
            });

        } catch (Exception e) {
            e.printStackTrace();
            releaseMediaPlayer();
            Toast.makeText(this, "Failed to play", Toast.LENGTH_SHORT).show();
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaPlayer = null;
        }
        if (currentlyPlayingPosition != -1 && !isDestroyed && adapter != null) {
            adapter.updatePlayState(currentlyPlayingPosition, false);
        }
        currentlyPlayingPosition = -1;
    }

    private void showSetAsDialog(int position) {
        if (isDestroyed || position < 0) return;

        List<RingtoneItem> currentList = (tabLayout.getSelectedTabPosition() == 0) ? ringtoneList : notificationList;
        if (position >= currentList.size()) return;

        RingtoneItem item = currentList.get(position);

        releaseMediaPlayer();

        int selectedTab = tabLayout.getSelectedTabPosition();
        String[] options;

        if (selectedTab == 1) {
            options = new String[]{"Set as Notification", "Cancel"};
        } else {
            options = new String[]{"Set as Ringtone", "Set as Notification", "Cancel"};
        }

        new AlertDialog.Builder(this)
                .setTitle("Set " + item.title)
                .setItems(options, (dialog, which) -> {
                    String option = options[which];
                    if (option.equals("Set as Ringtone")) {
                        setAsRingtone(position);
                    } else if (option.equals("Set as Notification")) {
                        setAsNotification(position);
                    }
                })
                .show();
    }

    private void setAsRingtone(int position) {
        if (isDestroyed || position < 0) return;

        List<RingtoneItem> currentList = (tabLayout.getSelectedTabPosition() == 0) ? ringtoneList : notificationList;
        if (position >= currentList.size()) return;

        RingtoneItem item = currentList.get(position);

        releaseMediaPlayer();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                showPermissionDialog("ringtone");
                return;
            }
        }

        try {
            Uri uri = Uri.parse(item.uri);
            RingtoneManager.setActualDefaultRingtoneUri(
                    RingtoneActivity.this,
                    RingtoneManager.TYPE_RINGTONE,
                    uri
            );
            Toast.makeText(RingtoneActivity.this, "Ringtone set successfully!", Toast.LENGTH_SHORT).show();
            if (adapter != null) {
                adapter.updateDefaultState(position);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(RingtoneActivity.this, "Failed to set ringtone", Toast.LENGTH_SHORT).show();
        }
    }

    private void setAsNotification(int position) {
        if (isDestroyed || position < 0) return;

        List<RingtoneItem> currentList = (tabLayout.getSelectedTabPosition() == 0) ? ringtoneList : notificationList;
        if (position >= currentList.size()) return;

        RingtoneItem item = currentList.get(position);

        releaseMediaPlayer();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.System.canWrite(this)) {
                showPermissionDialog("notification");
                return;
            }
        }

        try {
            Uri uri = Uri.parse(item.uri);
            RingtoneManager.setActualDefaultRingtoneUri(
                    RingtoneActivity.this,
                    RingtoneManager.TYPE_NOTIFICATION,
                    uri
            );
            Toast.makeText(RingtoneActivity.this, "Notification sound set successfully!", Toast.LENGTH_SHORT).show();
            if (adapter != null) {
                adapter.updateDefaultState(position);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(RingtoneActivity.this, "Failed to set notification sound", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPermissionDialog(String type) {
        new AlertDialog.Builder(this)
                .setTitle("Permission Required")
                .setMessage("To set a " + type + ", this app needs permission to modify system settings.\n\n" +
                        "On Samsung devices, this permission is hidden.\n\n" +
                        "Please follow these steps:\n" +
                        "1. Click 'Open Settings'\n" +
                        "2. Find your app in the list\n" +
                        "3. Toggle ON 'Modify system settings'\n\n" +
                        "If you don't see the option, please manually set the " + type + " from your device's Sound settings.")
                .setPositiveButton("Open Settings", (dialog, which) -> {
                    try {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS);
                        intent.setData(Uri.parse("package:" + getPackageName()));
                        startActivityForResult(intent, WRITE_SETTINGS_REQUEST_CODE);
                    } catch (Exception e) {
                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        intent.setData(Uri.parse("package:" + getPackageName()));
                        startActivityForResult(intent, WRITE_SETTINGS_REQUEST_CODE);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == WRITE_SETTINGS_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.System.canWrite(this)) {
                Toast.makeText(this, "Permission granted! Please try setting again.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Permission not granted. Please try again.", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        releaseMediaPlayer();
    }

    @Override
    protected void onStop() {
        super.onStop();
        releaseMediaPlayer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isDestroyed = true;
        releaseMediaPlayer();
        if (adapter != null) {
            adapter = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && !isDestroyed) {
            adapter.refreshStatus();
        }
    }

    public static class RingtoneItem {
        public String title;
        public String uri;
        public boolean isDefault;

        public RingtoneItem(String title, String uri, boolean isDefault) {
            this.title = title;
            this.uri = uri;
            this.isDefault = isDefault;
        }
    }

    private class RingtoneAdapter extends RecyclerView.Adapter<RingtoneAdapter.ViewHolder> {

        private List<RingtoneItem> items;
        private int playingPosition = -1;

        RingtoneAdapter(List<RingtoneItem> items) {
            this.items = items;
        }

        public void updateList(List<RingtoneItem> newItems) {
            this.items = newItems;
            notifyDataSetChanged();
        }

        public void refreshStatus() {
            if (!isDestroyed) {
                notifyDataSetChanged();
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_ringtone, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (isDestroyed || items == null || position >= items.size()) return;

            RingtoneItem item = items.get(position);

            holder.tvRingtoneName.setText(item.title);

            int selectedTab = tabLayout.getSelectedTabPosition();

            try {
                if (selectedTab == 0) {
                    Uri currentRingtone = RingtoneManager.getActualDefaultRingtoneUri(
                            RingtoneActivity.this,
                            RingtoneManager.TYPE_RINGTONE
                    );

                    if (item.isDefault) {
                        holder.tvRingtoneStatus.setText("Default Ringtone");
                        holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.holo_green_light));
                    } else if (currentRingtone != null && currentRingtone.toString().equals(item.uri)) {
                        holder.tvRingtoneStatus.setText("Currently Set");
                        holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.holo_blue_light));
                    } else {
                        holder.tvRingtoneStatus.setText("Available");
                        holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.darker_gray));
                    }
                } else {
                    Uri currentNotification = RingtoneManager.getActualDefaultRingtoneUri(
                            RingtoneActivity.this,
                            RingtoneManager.TYPE_NOTIFICATION
                    );

                    if (currentNotification != null && currentNotification.toString().equals(item.uri)) {
                        holder.tvRingtoneStatus.setText("Currently Set");
                        holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.holo_blue_light));
                    } else {
                        holder.tvRingtoneStatus.setText("Available");
                        holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.darker_gray));
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                holder.tvRingtoneStatus.setText("Available");
                holder.tvRingtoneStatus.setTextColor(getColor(android.R.color.darker_gray));
            }

            if (playingPosition == position && mediaPlayer != null) {
                try {
                    if (mediaPlayer.isPlaying()) {
                        holder.ivPlayIcon.setImageResource(R.drawable.ic_pause);
                    } else {
                        holder.ivPlayIcon.setImageResource(R.drawable.ic_play);
                    }
                } catch (Exception e) {
                    holder.ivPlayIcon.setImageResource(R.drawable.ic_play);
                }
            } else {
                holder.ivPlayIcon.setImageResource(R.drawable.ic_play);
            }

            holder.btnPlay.setOnClickListener(v -> {
                if (!isDestroyed) togglePlayPause(position);
            });

            holder.btnSet.setOnClickListener(v -> {
                if (!isDestroyed) showSetAsDialog(position);
            });

            holder.cardView.setOnClickListener(v -> {
                if (!isDestroyed) togglePlayPause(position);
            });
        }

        @Override
        public int getItemCount() {
            return items != null ? items.size() : 0;
        }

        public void updatePlayState(int position, boolean isPlaying) {
            if (isDestroyed) return;
            if (isPlaying) {
                playingPosition = position;
            } else {
                if (playingPosition == position) {
                    playingPosition = -1;
                }
            }
            notifyDataSetChanged();
        }

        public void updateDefaultState(int position) {
            if (!isDestroyed) {
                notifyDataSetChanged();
            }
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            CardView cardView;
            TextView tvRingtoneName, tvRingtoneStatus;
            LinearLayout btnPlay, btnSet;
            ImageView ivPlayIcon;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                cardView = (CardView) itemView;
                tvRingtoneName = itemView.findViewById(R.id.tvRingtoneName);
                tvRingtoneStatus = itemView.findViewById(R.id.tvRingtoneStatus);
                btnPlay = itemView.findViewById(R.id.btnPlay);
                btnSet = itemView.findViewById(R.id.btnSet);
                ivPlayIcon = itemView.findViewById(R.id.ivPlayIcon);
            }
        }
    }
}