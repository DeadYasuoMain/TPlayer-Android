package com.tplayer.app;

import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@OptIn(markerClass = UnstableApi.class)
public class PlayerActivity extends AppCompatActivity {

    private ExoPlayer player;
    private PlayerView playerView;
    private View controlsOverlay;
    private ImageButton btnPlayPauseCenter, btnPlayPauseBottom, btnRewind10, btnForward10, btnBack, btnPrev, btnNext;
    private LinearLayout shortcutLock, shortcutSpeed, shortcutFit, shortcutLight;
    private TextView tvSpeedText, tvCurrentTime, tvTotalTime, tvTitle;
    private SeekBar seekBar, seekBrightness;

    private Handler handler = new Handler(Looper.getMainLooper());
    private boolean controlsVisible = true;
    private boolean isLocked = false;
    private boolean brightnessVisible = false;
    private float currentSpeed = 1.0f;
    private int resizeMode = 0; // 0: Fit, 1: Zoom, 2: Fill
    private final float[] speeds = {0.5f, 1.0f, 1.5f, 2.0f};
    private int speedIndex = 1;

    private final Runnable hideControlsRunnable = () -> hideControls();

    private final Runnable updateProgressRunnable = new Runnable() {
        @Override
        public void run() {
            if (player != null) {
                long pos = player.getCurrentPosition();
                long dur = player.getDuration();
                tvCurrentTime.setText(formatTime(pos));
                tvTotalTime.setText(formatTime(dur));
                if (dur > 0) {
                    seekBar.setMax((int) dur);
                    seekBar.setProgress((int) pos);
                }
            }
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Full-screen immersive
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.hide(WindowInsetsCompat.Type.systemBars());
        insetsController.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.activity_player);

        // Bind views
        playerView = findViewById(R.id.player_view);
        controlsOverlay = findViewById(R.id.controls_overlay);
        btnPlayPauseCenter = findViewById(R.id.btn_play_pause_center);
        btnPlayPauseBottom = findViewById(R.id.btn_play_pause_bottom);
        btnRewind10 = findViewById(R.id.btn_rewind_10);
        btnForward10 = findViewById(R.id.btn_forward_10);
        btnBack = findViewById(R.id.btn_back);
        btnPrev = findViewById(R.id.btn_prev);
        btnNext = findViewById(R.id.btn_next);

        shortcutLock = findViewById(R.id.btn_lock);
        shortcutSpeed = findViewById(R.id.btn_speed);
        shortcutFit = findViewById(R.id.btn_fit);
        shortcutLight = findViewById(R.id.btn_light);
        tvSpeedText = findViewById(R.id.tv_speed);

        tvCurrentTime = findViewById(R.id.tv_current_time);
        tvTotalTime = findViewById(R.id.tv_total_time);
        tvTitle = findViewById(R.id.tv_player_title);
        seekBar = findViewById(R.id.seek_bar);
        seekBrightness = findViewById(R.id.seek_brightness_vertical);

        // Get video URI from intent
        Uri videoUri = getIntent().getData();
        String title = getIntent().getStringExtra("title");
        if (title != null) {
            tvTitle.setText(title);
        }

        // Setup ExoPlayer
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        if (videoUri != null) {
            player.setMediaItem(MediaItem.fromUri(videoUri));
            player.prepare();
            player.play();
        }

        // Listener for play state changes
        player.addListener(new Player.Listener() {
            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                int icon = isPlaying ? R.drawable.ic_pause_24 : R.drawable.ic_play_24;
                btnPlayPauseCenter.setImageResource(icon);
                btnPlayPauseBottom.setImageResource(icon);
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_ENDED) {
                    btnPlayPauseCenter.setImageResource(R.drawable.ic_play_24);
                    btnPlayPauseBottom.setImageResource(R.drawable.ic_play_24);
                    showControls();
                }
            }
        });

        setupControls();
        setupBrightnessSlider();
        handler.post(updateProgressRunnable);
        scheduleHideControls();
    }

    private void setupBrightnessSlider() {
        seekBrightness.setMax(100);
        seekBrightness.setProgress(70);
        seekBrightness.setVisibility(View.GONE);

        seekBrightness.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    float brightness = Math.max(0.01f, progress / 100f);
                    WindowManager.LayoutParams lp = getWindow().getAttributes();
                    lp.screenBrightness = brightness;
                    getWindow().setAttributes(lp);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(hideControlsRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                scheduleHideControls();
            }
        });
    }

    private void setupControls() {
        playerView.setOnClickListener(v -> toggleControls());

        View.OnClickListener playPauseListener = v -> {
            if (player.getPlaybackState() == Player.STATE_ENDED) {
                player.seekTo(0);
                player.prepare();
                player.play();
            } else if (player.isPlaying()) {
                player.pause();
            } else {
                player.play();
            }
            scheduleHideControls();
        };

        btnPlayPauseCenter.setOnClickListener(playPauseListener);
        btnPlayPauseBottom.setOnClickListener(playPauseListener);

        btnRewind10.setOnClickListener(v -> {
            player.seekTo(Math.max(0, player.getCurrentPosition() - 10000));
            scheduleHideControls();
        });

        btnForward10.setOnClickListener(v -> {
            player.seekTo(Math.min(player.getDuration(), player.getCurrentPosition() + 10000));
            scheduleHideControls();
        });

        btnBack.setOnClickListener(v -> finish());

        shortcutLock.setOnClickListener(v -> {
            isLocked = !isLocked;
            Toast.makeText(this, isLocked ? "Controls Locked" : "Controls Unlocked", Toast.LENGTH_SHORT).show();
            if (isLocked) hideControlsExceptLock();
            else showControls();
        });

        shortcutSpeed.setOnClickListener(v -> {
            speedIndex = (speedIndex + 1) % speeds.length;
            currentSpeed = speeds[speedIndex];
            player.setPlaybackSpeed(currentSpeed);
            tvSpeedText.setText(String.format(Locale.getDefault(), "%.1fx", currentSpeed));
            scheduleHideControls();
        });

        shortcutFit.setOnClickListener(v -> {
            resizeMode = (resizeMode + 1) % 3;
            // 0: Fit, 1: Zoom, 2: Fill
            int[] modes = {AspectRatioFrameLayout.RESIZE_MODE_FIT, AspectRatioFrameLayout.RESIZE_MODE_ZOOM, AspectRatioFrameLayout.RESIZE_MODE_FILL};
            playerView.setResizeMode(modes[resizeMode]);
            Toast.makeText(this, "Mode: " + (resizeMode == 0 ? "Fit" : resizeMode == 1 ? "Zoom" : "Fill"), Toast.LENGTH_SHORT).show();
            scheduleHideControls();
        });

        shortcutLight.setOnClickListener(v -> {
            brightnessVisible = !brightnessVisible;
            seekBrightness.setVisibility(brightnessVisible ? View.VISIBLE : View.GONE);
            if (brightnessVisible) handler.removeCallbacks(hideControlsRunnable);
            else scheduleHideControls();
        });

        // SeekBar
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    player.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                handler.removeCallbacks(hideControlsRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                scheduleHideControls();
            }
        });
    }

    private void toggleControls() {
        if (isLocked) {
            if (shortcutLock.getVisibility() == View.VISIBLE) {
                shortcutLock.setVisibility(View.GONE);
            } else {
                shortcutLock.setVisibility(View.VISIBLE);
                scheduleHideControls();
            }
            return;
        }
        if (controlsVisible) {
            hideControls();
        } else {
            showControls();
            scheduleHideControls();
        }
    }

    private void showControls() {
        controlsOverlay.setVisibility(View.VISIBLE);
        controlsOverlay.setAlpha(0f);
        controlsOverlay.animate().alpha(1f).setDuration(200).start();
        controlsVisible = true;
    }

    private void hideControls() {
        seekBrightness.setVisibility(View.GONE);
        brightnessVisible = false;
        controlsOverlay.animate().alpha(0f).setDuration(200).withEndAction(() -> {
            controlsOverlay.setVisibility(View.GONE);
        }).start();
        controlsVisible = false;
    }

    private void hideControlsExceptLock() {
        controlsOverlay.setVisibility(View.GONE);
        controlsVisible = false;
        shortcutLock.setVisibility(View.VISIBLE);
    }

    private void scheduleHideControls() {
        handler.removeCallbacks(hideControlsRunnable);
        handler.postDelayed(hideControlsRunnable, 3000);
    }

    private String formatTime(long ms) {
        if (ms <= 0) return "00:00";
        long hours = TimeUnit.MILLISECONDS.toHours(ms);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(ms) % 60;
        long seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60;
        if (hours > 0) {
            return String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) player.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
