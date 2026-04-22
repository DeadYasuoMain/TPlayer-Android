package com.tplayer.app.fragments;

import android.Manifest;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tplayer.app.PlayerActivity;
import com.tplayer.app.R;
import com.tplayer.app.adapters.VideoAdapter;
import com.tplayer.app.models.VideoItem;
import java.util.ArrayList;
import java.util.List;

public class LibraryFragment extends Fragment {

    private RecyclerView recyclerVideos;
    private View emptyState;
    private TextView tvVideoCount;
    private List<VideoItem> videoList = new ArrayList<>();
    private List<VideoItem> filteredList = new ArrayList<>();
    private VideoAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_library, container, false);

        recyclerVideos = view.findViewById(R.id.recycler_videos);
        emptyState = view.findViewById(R.id.empty_state);
        tvVideoCount = view.findViewById(R.id.tv_video_count);

        recyclerVideos.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new VideoAdapter(filteredList, video -> {
            Intent intent = new Intent(getContext(), PlayerActivity.class);
            intent.setData(video.getUri());
            intent.putExtra("title", video.getTitle());
            startActivity(intent);
        });
        recyclerVideos.setAdapter(adapter);

        view.findViewById(R.id.btn_search).setOnClickListener(v -> {
            showSearchDialog();
        });

        view.findViewById(R.id.btn_grant_permission).setOnClickListener(v -> requestPermission());

        checkPermissionAndLoad();
        return view;
    }

    private void checkPermissionAndLoad() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_VIDEO : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            loadVideos();
        } else {
            emptyState.setVisibility(View.VISIBLE);
            recyclerVideos.setVisibility(View.GONE);
        }
    }

    private void requestPermission() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ?
                Manifest.permission.READ_MEDIA_VIDEO : Manifest.permission.READ_EXTERNAL_STORAGE;
        requestPermissions(new String[]{permission}, 100);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadVideos();
        } else {
            Toast.makeText(getContext(), "Permission required to scan videos", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSearchDialog() {
        android.widget.EditText et = new android.widget.EditText(getContext());
        et.setHint("Search videos...");
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
            .setTitle("Search")
            .setView(et)
            .setPositiveButton("Search", (d, w) -> {
                filterVideos(et.getText().toString());
            })
            .setNegativeButton("Clear", (d, w) -> {
                filterVideos("");
            })
            .show();
    }

    private void filterVideos(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(videoList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (VideoItem item : videoList) {
                if (item.getTitle().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
        emptyState.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void loadVideos() {
        videoList.clear();
        Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ?
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL) :
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI;

        String[] projection = {
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE
        };

        String sortOrder = MediaStore.Video.Media.DATE_ADDED + " DESC";

        try (Cursor cursor = requireContext().getContentResolver().query(collection, projection, null, null, sortOrder)) {
            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID);
                int nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME);
                int durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION);
                int sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE);

                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idCol);
                    String name = cursor.getString(nameCol);
                    long duration = cursor.getLong(durCol);
                    long size = cursor.getLong(sizeCol);
                    Uri uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);

                    if (duration > 0) {
                        videoList.add(new VideoItem(name, uri, duration, size));
                    }
                }
            }
        }

        if (videoList.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerVideos.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerVideos.setVisibility(View.VISIBLE);
        }

        tvVideoCount.setText(videoList.size() + " videos");
        filteredList.clear();
        filteredList.addAll(videoList);
        adapter.notifyDataSetChanged();
    }
}
