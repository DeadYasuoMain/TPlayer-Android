package com.tplayer.app.models;

import android.net.Uri;

public class VideoItem {
    private String title;
    private Uri uri;
    private long durationMs;
    private long sizeBytes;

    public VideoItem(String title, Uri uri, long durationMs, long sizeBytes) {
        this.title = title;
        this.uri = uri;
        this.durationMs = durationMs;
        this.sizeBytes = sizeBytes;
    }

    public String getTitle() { return title; }
    public Uri getUri() { return uri; }
    public long getDurationMs() { return durationMs; }
    public long getSizeBytes() { return sizeBytes; }

    public String getFormattedDuration() {
        long totalSec = durationMs / 1000;
        long hours = totalSec / 3600;
        long minutes = (totalSec % 3600) / 60;
        long seconds = totalSec % 60;
        if (hours > 0) return String.format("%d:%02d:%02d", hours, minutes, seconds);
        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getFormattedSize() {
        if (sizeBytes >= 1073741824) return String.format("%.1f GB", sizeBytes / 1073741824.0);
        if (sizeBytes >= 1048576) return String.format("%.1f MB", sizeBytes / 1048576.0);
        return String.format("%.1f KB", sizeBytes / 1024.0);
    }
}
