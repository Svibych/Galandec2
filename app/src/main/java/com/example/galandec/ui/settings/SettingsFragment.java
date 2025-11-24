package com.example.galandec.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.galandec.databinding.FragmentSettingsBinding;
import android.os.Environment;
import org.json.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.util.Map;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;
    private static final String PREFS_NAME = "AppSettings";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_SOUND = "sound_enabled";
    private static final String KEY_VIBRATION = "vibration_enabled";
    private static final String KEY_AUTO_UPDATE = "auto_update_enabled";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        loadSettings();
        setupSettings();
        return binding.getRoot();
    }

    private void loadSettings() {
        binding.switchNotifications.setChecked(prefs.getBoolean(KEY_NOTIFICATIONS, true));
        binding.switchSound.setChecked(prefs.getBoolean(KEY_SOUND, true));
        binding.switchVibration.setChecked(prefs.getBoolean(KEY_VIBRATION, true));
        binding.switchAutoUpdate.setChecked(prefs.getBoolean(KEY_AUTO_UPDATE, false));
    }

    private void setupSettings() {
        binding.switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Уведомления включены" : "Уведомления отключены",
                    Toast.LENGTH_SHORT).show();
        });

        binding.switchSound.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_SOUND, isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Звук включен" : "Звук отключен",
                    Toast.LENGTH_SHORT).show();
        });

        binding.switchVibration.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_VIBRATION, isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Вибрация включена" : "Вибрация отключена",
                    Toast.LENGTH_SHORT).show();
        });

        binding.switchAutoUpdate.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_AUTO_UPDATE, isChecked).apply();
            Toast.makeText(getContext(),
                    isChecked ? "Автообновление включено" : "Автообновление отключено",
                    Toast.LENGTH_SHORT).show();
        });

        binding.buttonClearCache.setOnClickListener(v -> {
            clearAppCache();
            Toast.makeText(getContext(), "Кэш очищен", Toast.LENGTH_SHORT).show();
        });

        binding.buttonExportData.setOnClickListener(v -> {
            exportSettingsToJson();
        });

        binding.buttonResetSettings.setOnClickListener(v -> {
            prefs.edit()
                    .putBoolean(KEY_NOTIFICATIONS, true)
                    .putBoolean(KEY_SOUND, true)
                    .putBoolean(KEY_VIBRATION, true)
                    .putBoolean(KEY_AUTO_UPDATE, false)
                    .apply();
            loadSettings();
            Toast.makeText(getContext(), "Настройки сброшены", Toast.LENGTH_SHORT).show();
        });

        binding.buttonAbout.setOnClickListener(v -> {
            Toast.makeText(getContext(), "О приложении", Toast.LENGTH_SHORT).show();
        });
    }

    private void clearAppCache() {
        try {
            java.io.File cacheDir = requireContext().getCacheDir();
            deleteDir(cacheDir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean deleteDir(java.io.File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    boolean success = deleteDir(new java.io.File(dir, child));
                    if (!success) {
                        return false;
                    }
                }
            }
        }
        // либо файл, либо пустая папка
        return dir == null || dir.delete();
    }

    private void exportSettingsToJson() {
        try {
            Map<String, ?> allPrefs = prefs.getAll();
            JSONObject json = new JSONObject(allPrefs);
            String jsonString = json.toString(4);

            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) downloadsDir.mkdirs();
            File outFile = new File(downloadsDir, "settings_export.json");
            try (FileWriter writer = new FileWriter(outFile)) {
                writer.write(jsonString);
            }
            Toast.makeText(getContext(), "Экспортировано: " + outFile.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Ошибка экспорта: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 