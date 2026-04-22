package com.tplayer.app.fragments;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.tplayer.app.R;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

public class ExtensionsFragment extends Fragment {

    private RecyclerView recyclerView;
    private TabLayout tabLayout;
    private ExtensionAdapter adapter;
    private List<ExtItem> allExtensions = new ArrayList<>();
    private List<ExtItem> currentList = new ArrayList<>();
    private File extensionsDir;
    private Handler handler = new Handler(Looper.getMainLooper());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_extensions, container, false);

        // Create extensions directory in app's internal storage
        extensionsDir = new File(requireContext().getFilesDir(), "extensions");
        if (!extensionsDir.exists()) extensionsDir.mkdirs();

        tabLayout = view.findViewById(R.id.tab_layout);
        recyclerView = view.findViewById(R.id.recycler_extensions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Build extension data
        allExtensions.add(new ExtItem("Anime World", "v1.0.5", "English • Anime", "anime_world", 2400));
        allExtensions.add(new ExtItem("CineStream HD", "v2.1.0", "Hindi • Movies", "cinestream_hd", 3800));
        allExtensions.add(new ExtItem("Desi Flix", "v1.4.1", "Hindi • Series", "desi_flix", 1900));
        allExtensions.add(new ExtItem("Global Docs", "v3.0.0", "Multi • Documentary", "global_docs", 4200));
        allExtensions.add(new ExtItem("K-Drama Hub", "v1.2.3", "Korean • Drama", "kdrama_hub", 2800));
        allExtensions.add(new ExtItem("Manga Stream", "v2.0.1", "Japanese • Manga", "manga_stream", 3100));

        // Check which are actually installed (file exists on disk)
        for (ExtItem ext : allExtensions) {
            File extFile = new File(extensionsDir, ext.key + ".tpx");
            ext.installed = extFile.exists();
        }

        adapter = new ExtensionAdapter();
        recyclerView.setAdapter(adapter);
        showBrowseList();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) showBrowseList();
                else showInstalledList();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        return view;
    }

    private void showBrowseList() {
        currentList.clear();
        currentList.addAll(allExtensions);
        adapter.notifyDataSetChanged();
    }

    private void showInstalledList() {
        currentList.clear();
        for (ExtItem ext : allExtensions) {
            if (ext.installed) currentList.add(ext);
        }
        adapter.notifyDataSetChanged();
    }

    /** Simulates download and creates a real file on disk */
    private void downloadExtension(ExtItem ext, ProgressBar progress, MaterialButton btn) {
        ext.downloading = true;
        btn.setEnabled(false);
        btn.setText("...");
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(0);

        // Simulate download in steps
        final int totalSteps = 20;
        final long stepDelay = ext.sizeKb / totalSteps; // ~realistic timing

        for (int i = 1; i <= totalSteps; i++) {
            final int step = i;
            handler.postDelayed(() -> {
                if (!isAdded()) return;
                int percent = (step * 100) / totalSteps;
                progress.setProgress(percent);

                if (step == totalSteps) {
                    // Actually write file to disk
                    try {
                        File extFile = new File(extensionsDir, ext.key + ".tpx");
                        FileOutputStream fos = new FileOutputStream(extFile);
                        // Write extension metadata as JSON
                        String content = "{\n" +
                                "  \"name\": \"" + ext.name + "\",\n" +
                                "  \"version\": \"" + ext.version + "\",\n" +
                                "  \"language\": \"" + ext.lang + "\",\n" +
                                "  \"key\": \"" + ext.key + "\",\n" +
                                "  \"installed\": true,\n" +
                                "  \"size_kb\": " + ext.sizeKb + "\n" +
                                "}";
                        fos.write(content.getBytes());
                        fos.close();

                        ext.installed = true;
                        ext.downloading = false;
                        progress.setVisibility(View.GONE);
                        updateButtonState(btn, true);
                        btn.setEnabled(true);
                        Toast.makeText(getContext(), "✅ " + ext.name + " installed!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        ext.downloading = false;
                        progress.setVisibility(View.GONE);
                        btn.setEnabled(true);
                        updateButtonState(btn, false);
                        Toast.makeText(getContext(), "❌ Install failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }, stepDelay * i);
        }
    }

    /** Actually deletes extension file from disk */
    private void uninstallExtension(ExtItem ext, MaterialButton btn) {
        File extFile = new File(extensionsDir, ext.key + ".tpx");
        if (extFile.exists()) {
            extFile.delete();
        }
        ext.installed = false;
        updateButtonState(btn, false);
        Toast.makeText(getContext(), "🗑️ " + ext.name + " uninstalled", Toast.LENGTH_SHORT).show();

        if (tabLayout.getSelectedTabPosition() == 1) {
            showInstalledList();
        }
    }

    private void updateButtonState(MaterialButton btn, boolean installed) {
        if (installed) {
            btn.setText("Uninstall");
            btn.setIconResource(R.drawable.ic_settings_24);
            btn.setTextColor(getResources().getColor(R.color.error, null));
            btn.setIconTintResource(R.color.error);
        } else {
            btn.setText("Install");
            btn.setIconResource(R.drawable.ic_download_24);
            btn.setTextColor(getResources().getColor(R.color.primary, null));
            btn.setIconTintResource(R.color.primary);
        }
    }

    private class ExtensionAdapter extends RecyclerView.Adapter<ExtensionAdapter.VH> {
        @NonNull @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_extension, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            ExtItem ext = currentList.get(position);
            holder.name.setText(ext.name);
            holder.info.setText(ext.version + " • " + ext.lang + " • " + ext.sizeKb + " KB");
            holder.progress.setVisibility(ext.downloading ? View.VISIBLE : View.GONE);

            updateButtonState(holder.installBtn, ext.installed);
            holder.installBtn.setEnabled(!ext.downloading);

            holder.installBtn.setOnClickListener(v -> {
                if (ext.downloading) return;
                if (ext.installed) {
                    uninstallExtension(ext, holder.installBtn);
                } else {
                    downloadExtension(ext, holder.progress, holder.installBtn);
                }
            });
        }

        @Override public int getItemCount() { return currentList.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView name, info;
            MaterialButton installBtn;
            ProgressBar progress;
            VH(View v) {
                super(v);
                name = v.findViewById(R.id.tv_ext_name);
                info = v.findViewById(R.id.tv_ext_info);
                installBtn = v.findViewById(R.id.btn_install);
                progress = v.findViewById(R.id.progress_download);
            }
        }
    }

    private static class ExtItem {
        String name, version, lang, key;
        long sizeKb;
        boolean installed, downloading;
        ExtItem(String name, String version, String lang, String key, long sizeKb) {
            this.name = name; this.version = version; this.lang = lang; this.key = key; this.sizeKb = sizeKb;
        }
    }
}
