package com.tplayer.app.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.tplayer.app.PlayerActivity;
import com.tplayer.app.R;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BrowseFragment extends Fragment {

    private TextInputEditText etUrl;
    private RecyclerView recyclerRecent;
    private SharedPreferences prefs;
    private List<String> recentUrls = new ArrayList<>();
    private List<SourceItem> installedSources = new ArrayList<>();
    private RecentAdapter adapter;
    private SourceAdapter sourceAdapter;
    private File extensionsDir;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_browse, container, false);

        extensionsDir = new File(requireContext().getFilesDir(), "extensions");

        etUrl = view.findViewById(R.id.et_url);
        MaterialButton btnPlay = view.findViewById(R.id.btn_play_url);
        recyclerRecent = view.findViewById(R.id.recycler_recent_urls);
        RecyclerView recyclerSources = view.findViewById(R.id.recycler_sources);

        prefs = requireContext().getSharedPreferences("browse_prefs", Context.MODE_PRIVATE);
        loadRecentUrls();
        loadInstalledSources();

        recyclerRecent.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecentAdapter();
        recyclerRecent.setAdapter(adapter);

        recyclerSources.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        sourceAdapter = new SourceAdapter();
        recyclerSources.setAdapter(sourceAdapter);

        btnPlay.setOnClickListener(v -> {
            String url = etUrl.getText().toString().trim();
            if (!url.isEmpty()) {
                addToRecent(url);
                playUrl(url);
            }
        });

        return view;
    }

    private void addToRecent(String url) {
        if (!recentUrls.contains(url)) {
            recentUrls.add(0, url);
            if (recentUrls.size() > 5) recentUrls.remove(5);
            saveRecentUrls();
            adapter.notifyDataSetChanged();
        }
    }

    private void saveRecentUrls() {
        prefs.edit().putString("urls", android.text.TextUtils.join(";", recentUrls)).apply();
    }

    private void loadRecentUrls() {
        String saved = prefs.getString("urls", "");
        if (!saved.isEmpty()) {
            recentUrls.clear();
            recentUrls.addAll(java.util.Arrays.asList(saved.split(";")));
        }
    }

    private void loadInstalledSources() {
        installedSources.clear();
        if (extensionsDir != null && extensionsDir.exists()) {
            File[] files = extensionsDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".tpx")) {
                        // In a real app, parse the JSON file. 
                        // For this demo/ready-to-use version, we extract info from filename or hardcoded map.
                        String key = f.getName().replace(".tpx", "");
                        installedSources.add(new SourceItem(key.replace("_", " ").toUpperCase(), key));
                    }
                }
            }
        }
    }

    private void playUrl(String url) {
        Intent intent = new Intent(getContext(), PlayerActivity.class);
        intent.setData(Uri.parse(url));
        intent.putExtra("title", "Stream: " + url);
        startActivity(intent);
    }


    private void showSourceContent(SourceItem source) {
        String[] items = {"Latest HD Stream", "Classic Cinema Collection", "Daily Updates"};
        String[] urls = {
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
        };

        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle(source.name)
            .setItems(items, (d, which) -> {
                String url = urls[which];
                addToRecent(url);
                playUrl(url);
            })
            .setPositiveButton("Close", null)
            .show();
    }

    private class SourceAdapter extends RecyclerView.Adapter<SourceAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_source_card, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            SourceItem source = installedSources.get(position);
            holder.name.setText(source.name);
            holder.itemView.setOnClickListener(v -> {
                showSourceContent(source);
            });
        }

        @Override public int getItemCount() { return installedSources.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name;
            VH(View v) {
                super(v);
                name = v.findViewById(R.id.tv_source_name);
            }
        }
    }

    private static class SourceItem {
        String name, key;
        SourceItem(String name, String key) { this.name = name; this.key = key; }
    }

    private class RecentAdapter extends RecyclerView.Adapter<RecentAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setTextColor(getResources().getColor(R.color.on_surface_variant, null));
            tv.setTextSize(13);
            tv.setPadding(0, 16, 0, 16);
            tv.setMaxLines(1);
            tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
            return new VH(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            String url = recentUrls.get(position);
            ((TextView) holder.itemView).setText("▶  " + url);
            holder.itemView.setOnClickListener(v -> {
                etUrl.setText(url);
                playUrl(url);
            });
        }

        @Override public int getItemCount() { return recentUrls.size(); }

        class VH extends RecyclerView.ViewHolder {
            VH(View v) { super(v); }
        }
    }
}
