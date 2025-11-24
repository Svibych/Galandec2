package com.example.galandec.ui.more;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.example.galandec.databinding.FragmentMoreBinding;

public class MoreFragment extends Fragment {

    private FragmentMoreBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMoreBinding.inflate(inflater, container, false);

        setupButtons();
        return binding.getRoot();
    }

    private void setupButtons() {
        // Кнопка Датчики
        binding.buttonSensors.setOnClickListener(v -> {
            // Здесь можно добавить навигацию к датчикам
        });

        // Кнопка Автоматизация
        binding.buttonAutomation.setOnClickListener(v -> {
            // Здесь можно добавить навигацию к автоматизации
        });

        // Кнопка Аккаунт
        binding.buttonAccount.setOnClickListener(v -> {
            // Здесь можно добавить навигацию к аккаунту
        });

        // Кнопка Настройки
        binding.buttonSettings.setOnClickListener(v -> {
            // Здесь можно добавить навигацию к настройкам
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 