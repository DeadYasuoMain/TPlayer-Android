package com.tplayer.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.tplayer.app.R;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        setupSettingItem(view.findViewById(R.id.setting_appearance), "Appearance", "Dark mode, themes", R.drawable.ic_brightness_24);
        setupSettingItem(view.findViewById(R.id.setting_language), "Language", "English (US)", R.drawable.ic_browse_24);

        setupSettingItem(view.findViewById(R.id.setting_quality), "Video Quality", "Auto (High)", R.drawable.ic_video_24);
        setupSettingItem(view.findViewById(R.id.setting_autoplay), "Autoplay", "Play next video automatically", R.drawable.ic_play_24);
        setupSettingItem(view.findViewById(R.id.setting_hardware), "Hardware Acceleration", "Enabled", R.drawable.ic_settings_24);
        setupSettingItem(view.findViewById(R.id.setting_subtitles), "Subtitles", "Style, size, language", R.drawable.ic_extension_24);

        setupSettingItem(view.findViewById(R.id.setting_download_location), "Download Location", "/Internal/TPlayer/Downloads", R.drawable.ic_download_24);
        setupSettingItem(view.findViewById(R.id.setting_wifi_only), "Download on WiFi only", "Off", R.drawable.ic_video_24);

        setupSettingItem(view.findViewById(R.id.setting_auto_update_ext), "Auto-update Extensions", "On", R.drawable.ic_extension_24);
        setupSettingItem(view.findViewById(R.id.setting_clear_cache), "Clear Cache", "0.0 MB", R.drawable.ic_settings_24);
        setupSettingItem(view.findViewById(R.id.setting_about), "About T Player", "Version 1.0.0", R.drawable.ic_play_24);

        return view;
    }

    private void setupSettingItem(View item, String title, String desc, int iconRes) {
        if (item == null) return;
        TextView tvTitle = item.findViewById(R.id.tv_setting_title);
        TextView tvDesc = item.findViewById(R.id.tv_setting_desc);
        ImageView ivIcon = item.findViewById(R.id.iv_setting_icon);

        tvTitle.setText(title);
        tvDesc.setText(desc);
        if (iconRes != 0) ivIcon.setImageResource(iconRes);

        item.setOnClickListener(v -> {
            if (title.equals("Clear Cache")) {
                clearCache();
            } else if (title.equals("About T Player")) {
                showAboutDialog();
            } else {
                Toast.makeText(getContext(), title + " clicked", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearCache() {
        try {
            java.io.File dir = requireContext().getCacheDir();
            deleteDir(dir);
            Toast.makeText(getContext(), "Cache Cleared Successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean deleteDir(java.io.File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (String child : children) {
                boolean success = deleteDir(new java.io.File(dir, child));
                if (!success) return false;
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        } else {
            return false;
        }
    }

    private void showAboutDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("About T Player")
            .setMessage("Version: 1.0.0 (Retail Build)\nDeveloped by: Thanet Projects\n\n© 2026 T Player. All rights reserved.")
            .setPositiveButton("OK", null)
            .show();
    }
}
