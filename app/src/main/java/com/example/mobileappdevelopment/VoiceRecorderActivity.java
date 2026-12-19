package com.example.mobileappdevelopment;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class VoiceRecorderActivity extends AppCompatActivity {

    private TextView tvTimer, tvStatus;
    private LinearLayout btnRecord, btnPauseResume, btnStop, controlButtons;
    private TextView tvPauseResume, btnRecordingsList;
    private LinearLayout waveformContainer;
    private RecyclerView rvRecordings;

    private MediaRecorder mediaRecorder;
    private MediaPlayer mediaPlayer;
    private String currentRecordingPath = null;
    private boolean isRecording = false;
    private boolean isPaused = false;
    private int elapsedSeconds = 0;
    private Timer timer;

    private MediaPlayer currentPlayingPlayer = null;
    private int currentPlayingPosition = -1;
    private Runnable playbackUpdater;
    private List<RecordingItem> recordingsList = new ArrayList<>();

    private static final int REQUEST_PERMISSION_CODE = 100;
    private boolean permissionsGranted = false;

    private List<View> waveformBars = new ArrayList<>();
    private Handler handler = new Handler();
    private Handler waveformHandler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_recorder);

        initViews();
        setupWaveform();
        setupClickListeners();
        checkAndRequestPermissions();
    }

    private void initViews() {
        tvTimer = findViewById(R.id.tvTimer);
        tvStatus = findViewById(R.id.tvStatus);
        btnRecordingsList = findViewById(R.id.btnRecordingsList);
        btnRecord = findViewById(R.id.btnRecord);
        btnPauseResume = findViewById(R.id.btnPauseResume);
        btnStop = findViewById(R.id.btnStop);
        controlButtons = findViewById(R.id.controlButtons);
        tvPauseResume = findViewById(R.id.tvPauseResume);
        waveformContainer = findViewById(R.id.waveformContainer);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupWaveform() {
        int[] barHeights = {20, 40, 60, 80, 100, 120, 100, 80, 60, 40, 20};
        waveformContainer.removeAllViews();
        waveformBars.clear();

        for (int height : barHeights) {
            View bar = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(8, height);
            params.setMargins(4, 0, 4, 0);
            bar.setLayoutParams(params);
            bar.setBackgroundColor(0xFFFF3B30);
            bar.setAlpha(0.3f);
            waveformContainer.addView(bar);
            waveformBars.add(bar);
        }
    }

    private void animateWaveform(boolean isActive) {
        if (isActive) {
            waveformHandler.post(new Runnable() {
                @Override
                public void run() {
                    if (!isRecording && !isPaused) return;

                    for (View bar : waveformBars) {
                        int newHeight = 20 + (int) (Math.random() * 150);
                        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) bar.getLayoutParams();
                        params.height = newHeight;
                        bar.setLayoutParams(params);
                        bar.setAlpha(0.6f + (float) Math.random() * 0.4f);
                    }

                    if (isRecording || isPaused) {
                        waveformHandler.postDelayed(this, 100);
                    }
                }
            });
        } else {
            waveformHandler.removeCallbacksAndMessages(null);
            int[] barHeights = {20, 40, 60, 80, 100, 120, 100, 80, 60, 40, 20};
            for (int i = 0; i < waveformBars.size() && i < barHeights.length; i++) {
                View bar = waveformBars.get(i);
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) bar.getLayoutParams();
                params.height = barHeights[i];
                bar.setLayoutParams(params);
                bar.setAlpha(0.3f);
            }
        }
    }

    private void setupClickListeners() {
        btnRecordingsList.setOnClickListener(v -> showRecordingsList());

        btnRecord.setOnClickListener(v -> {
            if (permissionsGranted) {
                startRecording();
            } else {
                Toast.makeText(this, "Please grant permissions first", Toast.LENGTH_SHORT).show();
                checkAndRequestPermissions();
            }
        });

        btnPauseResume.setOnClickListener(v -> {
            if (isPaused) {
                resumeRecording();
            } else if (isRecording) {
                pauseRecording();
            }
        });

        btnStop.setOnClickListener(v -> stopRecording());
    }

    private void checkAndRequestPermissions() {
        List<String> missingPermissions = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            missingPermissions.add(Manifest.permission.RECORD_AUDIO);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(Manifest.permission.READ_MEDIA_AUDIO);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
        }

        if (missingPermissions.isEmpty()) {
            permissionsGranted = true;
            tvStatus.setText("Ready to record");
        } else {
            ActivityCompat.requestPermissions(this,
                    missingPermissions.toArray(new String[0]),
                    REQUEST_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                permissionsGranted = true;
                tvStatus.setText("Ready to record");
                Toast.makeText(this, "Permissions granted!", Toast.LENGTH_SHORT).show();
            } else {
                permissionsGranted = false;
                tvStatus.setText("Permission denied");
                Toast.makeText(this, "Please grant permissions to record audio", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startRecording() {
        if (!permissionsGranted) {
            Toast.makeText(this, "Please grant permissions first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String fileName = "Recording_" + timeStamp + ".mp3";

            File recordingsDir = new File(getExternalFilesDir(null), "VoiceRecorder");
            if (!recordingsDir.exists()) {
                recordingsDir.mkdirs();
            }
            File audioFile = new File(recordingsDir, fileName);
            currentRecordingPath = audioFile.getAbsolutePath();

            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setOutputFile(currentRecordingPath);
            mediaRecorder.prepare();
            mediaRecorder.start();

            isRecording = true;
            isPaused = false;
            elapsedSeconds = 0;
            startTimer();

            btnRecord.setVisibility(View.GONE);
            controlButtons.setVisibility(View.VISIBLE);
            tvStatus.setText("Recording...");
            animateWaveform(true);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to start recording", Toast.LENGTH_SHORT).show();
        }
    }

    private void pauseRecording() {
        if (mediaRecorder != null && isRecording) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder.pause();
            }
            isPaused = true;
            tvPauseResume.setText("Resume");
            tvStatus.setText("Paused");
            if (timer != null) timer.cancel();
        }
    }

    private void resumeRecording() {
        if (mediaRecorder != null && isPaused) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder.resume();
            }
            isPaused = false;
            tvPauseResume.setText("Pause");
            tvStatus.setText("Recording...");
            startTimer();
        }
    }

    private void stopRecording() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.stop();
                mediaRecorder.release();
                mediaRecorder = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        isRecording = false;
        isPaused = false;
        if (timer != null) timer.cancel();

        btnRecord.setVisibility(View.VISIBLE);
        controlButtons.setVisibility(View.GONE);
        tvStatus.setText("Recording saved");
        animateWaveform(false);
        resetTimer();

        Toast.makeText(this, "Recording saved", Toast.LENGTH_LONG).show();
        loadRecordings();
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                runOnUiThread(() -> {
                    if (!isPaused && isRecording) {
                        elapsedSeconds++;
                        updateTimerDisplay();
                    }
                });
            }
        }, 1000, 1000);
    }

    private void updateTimerDisplay() {
        int hours = elapsedSeconds / 3600;
        int minutes = (elapsedSeconds % 3600) / 60;
        int seconds = elapsedSeconds % 60;
        tvTimer.setText(String.format("%02d:%02d:%02d", hours, minutes, seconds));
    }

    private void resetTimer() {
        elapsedSeconds = 0;
        updateTimerDisplay();
    }

    private void showRecordingsList() {
        loadRecordings();

        if (recordingsList.isEmpty()) {
            Toast.makeText(this, "No recordings found", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_recordings_list, null);
        rvRecordings = dialogView.findViewById(R.id.rvRecordings);
        rvRecordings.setLayoutManager(new LinearLayoutManager(this));

        RecordingAdapter adapter = new RecordingAdapter(recordingsList, new RecordingAdapter.OnRecordingActionListener() {
            @Override
            public void onPlay(RecordingItem item, int position) {
                playRecording(item, position);
            }

            @Override
            public void onDelete(RecordingItem item, int position) {
                deleteRecording(item, position);
            }
        });
        rvRecordings.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();
        dialog.show();
    }

    private void loadRecordings() {
        recordingsList.clear();
        File recordingsDir = new File(getExternalFilesDir(null), "VoiceRecorder");

        if (recordingsDir.exists()) {
            File[] files = recordingsDir.listFiles((dir, name) -> name.endsWith(".mp3"));
            if (files != null) {
                for (File file : files) {
                    recordingsList.add(new RecordingItem(file.getAbsolutePath(), file.getName(), file.length(), file.lastModified()));
                }
            }
        }
    }

    private void playRecording(RecordingItem item, int position) {
        if (currentPlayingPlayer != null && currentPlayingPosition == position) {
            if (currentPlayingPlayer.isPlaying()) {
                currentPlayingPlayer.pause();
                updatePlayButton(position, "Play");
                if (playbackUpdater != null) handler.removeCallbacks(playbackUpdater);
            } else {
                currentPlayingPlayer.start();
                updatePlayButton(position, "Pause");
                startProgressUpdater(position);
            }
            return;
        }

        if (currentPlayingPlayer != null) {
            currentPlayingPlayer.release();
            if (playbackUpdater != null) handler.removeCallbacks(playbackUpdater);
            updatePlayButton(currentPlayingPosition, "Play");
        }

        try {
            MediaPlayer player = new MediaPlayer();
            player.setDataSource(item.path);
            player.prepare();
            player.start();

            currentPlayingPlayer = player;
            currentPlayingPosition = position;
            updatePlayButton(position, "Pause");
            startProgressUpdater(position);

            player.setOnCompletionListener(mp -> {
                updatePlayButton(position, "Play");
                if (playbackUpdater != null) handler.removeCallbacks(playbackUpdater);
                currentPlayingPlayer = null;
                currentPlayingPosition = -1;
            });
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Cannot play file", Toast.LENGTH_SHORT).show();
        }
    }

    private void startProgressUpdater(int position) {
        if (playbackUpdater != null) handler.removeCallbacks(playbackUpdater);

        playbackUpdater = new Runnable() {
            @Override
            public void run() {
                if (currentPlayingPlayer != null && currentPlayingPlayer.isPlaying() && currentPlayingPosition == position) {
                    updateProgressBar(position);
                    handler.postDelayed(this, 500);
                }
            }
        };
        handler.post(playbackUpdater);
    }

    private void updateProgressBar(int position) {
        if (rvRecordings != null && rvRecordings.getLayoutManager() != null) {
            RecyclerView.ViewHolder holder = rvRecordings.findViewHolderForAdapterPosition(position);
            if (holder != null && holder.itemView != null) {
                LinearLayout llProgress = holder.itemView.findViewById(R.id.llProgress);
                ProgressBar progressBar = holder.itemView.findViewById(R.id.progressBar);
                TextView tvCurrentTime = holder.itemView.findViewById(R.id.tvCurrentTime);
                TextView tvTotalTime = holder.itemView.findViewById(R.id.tvTotalTime);

                llProgress.setVisibility(View.VISIBLE);
                int total = currentPlayingPlayer.getDuration() / 1000;
                int current = currentPlayingPlayer.getCurrentPosition() / 1000;
                progressBar.setMax(total);
                progressBar.setProgress(current);
                tvCurrentTime.setText(formatTime(current));
                tvTotalTime.setText(formatTime(total));
            }
        }
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", minutes, secs);
    }

    private void updatePlayButton(int position, String text) {
        if (rvRecordings != null && rvRecordings.getLayoutManager() != null) {
            RecyclerView.ViewHolder holder = rvRecordings.findViewHolderForAdapterPosition(position);
            if (holder != null && holder.itemView != null) {
                TextView tvPlayPause = holder.itemView.findViewById(R.id.tvPlayPause);
                if (tvPlayPause != null) {
                    tvPlayPause.setText(text);
                }
            }
        }
    }

    private void deleteRecording(RecordingItem item, int position) {
        File file = new File(item.path);
        if (file.exists()) {
            file.delete();
            recordingsList.remove(position);
            if (rvRecordings != null && rvRecordings.getAdapter() != null) {
                rvRecordings.getAdapter().notifyItemRemoved(position);
            }
            Toast.makeText(this, "Recording deleted", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaRecorder != null) {
            mediaRecorder.release();
            mediaRecorder = null;
        }
        if (currentPlayingPlayer != null) {
            currentPlayingPlayer.release();
            currentPlayingPlayer = null;
        }
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        waveformHandler.removeCallbacksAndMessages(null);
    }

    private static class RecordingItem {
        String path, name;
        long size, date;
        RecordingItem(String path, String name, long size, long date) {
            this.path = path;
            this.name = name;
            this.size = size;
            this.date = date;
        }
    }

    private class RecordingAdapter extends RecyclerView.Adapter<RecordingAdapter.ViewHolder> {

        private List<RecordingItem> items;
        private OnRecordingActionListener listener;

        interface OnRecordingActionListener {
            void onPlay(RecordingItem item, int position);
            void onDelete(RecordingItem item, int position);
        }

        RecordingAdapter(List<RecordingItem> items, OnRecordingActionListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.item_recording, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            RecordingItem item = items.get(position);

            String name = item.name.replace(".mp3", "");
            holder.tvFileName.setText(name);

            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault());
            holder.tvFileDate.setText(sdf.format(new Date(item.date)));

            holder.btnPlayPause.setOnClickListener(v -> listener.onPlay(item, position));
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(item, position));

            if (currentPlayingPosition == position && currentPlayingPlayer != null && currentPlayingPlayer.isPlaying()) {
                holder.tvPlayPause.setText("Pause");
                holder.llProgress.setVisibility(View.VISIBLE);
            } else {
                holder.tvPlayPause.setText("Play");
                holder.llProgress.setVisibility(View.GONE);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvFileName, tvFileDate, tvPlayPause;
            LinearLayout btnPlayPause, btnDelete, llProgress;
            ProgressBar progressBar;
            TextView tvCurrentTime, tvTotalTime;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvFileName = itemView.findViewById(R.id.tvFileName);
                tvFileDate = itemView.findViewById(R.id.tvFileDate);
                tvPlayPause = itemView.findViewById(R.id.tvPlayPause);
                btnPlayPause = itemView.findViewById(R.id.btnPlayPause);
                btnDelete = itemView.findViewById(R.id.btnDelete);
                llProgress = itemView.findViewById(R.id.llProgress);
                progressBar = itemView.findViewById(R.id.progressBar);
                tvCurrentTime = itemView.findViewById(R.id.tvCurrentTime);
                tvTotalTime = itemView.findViewById(R.id.tvTotalTime);
            }
        }
    }
}