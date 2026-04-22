package com.tplayer.app;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.tplayer.app.fragments.LibraryFragment;
import com.tplayer.app.fragments.ExtensionsFragment;
import com.tplayer.app.fragments.BrowseFragment;
import com.tplayer.app.fragments.SettingsFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            if (item.getItemId() == R.id.nav_library) {
                selectedFragment = new LibraryFragment();
            } else if (item.getItemId() == R.id.nav_extensions) {
                selectedFragment = new ExtensionsFragment();
            } else if (item.getItemId() == R.id.nav_browse) {
                selectedFragment = new BrowseFragment();
            } else if (item.getItemId() == R.id.nav_settings) {
                selectedFragment = new SettingsFragment();
            }
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit();
                return true;
            }
            return false;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_library);
        }
    }
}
