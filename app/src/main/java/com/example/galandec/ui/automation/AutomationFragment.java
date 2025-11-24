package com.example.galandec.ui.automation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.galandec.databinding.FragmentAutomationBinding;

public class AutomationFragment extends Fragment {

    private FragmentAutomationBinding binding;
    private AutomationViewModel automationViewModel;
    private AutomationAdapter automationAdapter;

    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        automationViewModel = new ViewModelProvider(this).get(AutomationViewModel.class);
        binding = FragmentAutomationBinding.inflate(inflater, container, false);

        setupAutomation();
        return binding.getRoot();
    }

    private void setupAutomation() {
        // Настройка RecyclerView для списка сцен
        automationAdapter = new AutomationAdapter(automationViewModel.getScenes().getValue());
        binding.recyclerViewScenes.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewScenes.setAdapter(automationAdapter);

        // Кнопка добавления новой сцены
        binding.fabAddScene.setOnClickListener(v -> {
            automationViewModel.addNewScene();
            Toast.makeText(getContext(), "Добавлена новая сцена", Toast.LENGTH_SHORT).show();
        });

        // Кнопка включения/выключения всех сцен
        binding.switchAllScenes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            automationViewModel.setAllScenesEnabled(isChecked);
            Toast.makeText(getContext(), 
                isChecked ? "Все сцены включены" : "Все сцены отключены", 
                Toast.LENGTH_SHORT).show();
        });

        // Кнопка экспорта сцен
        binding.buttonExportScenes.setOnClickListener(v -> {
            automationViewModel.exportScenes();
            Toast.makeText(getContext(), "Сцены экспортированы", Toast.LENGTH_SHORT).show();
        });

        // Кнопка импорта сцен
        binding.buttonImportScenes.setOnClickListener(v -> {
            automationViewModel.importScenes();
            Toast.makeText(getContext(), "Сцены импортированы", Toast.LENGTH_SHORT).show();
        });

        // Кнопка очистки всех сцен
        binding.buttonClearAllScenes.setOnClickListener(v -> {
            automationViewModel.clearAllScenes();
            Toast.makeText(getContext(), "Все сцены удалены", Toast.LENGTH_SHORT).show();
        });

        // Наблюдаем за изменениями в списке сцен
        automationViewModel.getScenes().observe(getViewLifecycleOwner(), scenes -> {
            automationAdapter.updateScenes(scenes);
        });

        // Наблюдаем за состоянием всех сцен
        automationViewModel.getAllScenesEnabled().observe(getViewLifecycleOwner(), enabled -> {
            binding.switchAllScenes.setChecked(enabled);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 