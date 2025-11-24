package com.example.galandec.ui.automation;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class AutomationViewModel extends ViewModel {

    private MutableLiveData<List<AutomationScene>> scenes;
    private MutableLiveData<Boolean> allScenesEnabled;

    public AutomationViewModel() {
        scenes = new MutableLiveData<>(new ArrayList<>());
        allScenesEnabled = new MutableLiveData<>(false);
        
        // Добавляем несколько примеров сцен
        List<AutomationScene> initialScenes = new ArrayList<>();
        initialScenes.add(new AutomationScene("Утренний режим", "Включение света и отопления", true));
        initialScenes.add(new AutomationScene("Вечерний режим", "Приглушение света", false));
        initialScenes.add(new AutomationScene("Ночной режим", "Отключение всех систем", true));
        initialScenes.add(new AutomationScene("Экономичный режим", "Минимальное потребление энергии", false));
        
        scenes.setValue(initialScenes);
    }

    public LiveData<List<AutomationScene>> getScenes() {
        return scenes;
    }

    public LiveData<Boolean> getAllScenesEnabled() {
        return allScenesEnabled;
    }

    public void addNewScene() {
        List<AutomationScene> currentScenes = scenes.getValue();
        if (currentScenes != null) {
            currentScenes.add(new AutomationScene("Новая сцена", "Описание новой сцены", false));
            scenes.setValue(currentScenes);
        }
    }

    public void setAllScenesEnabled(boolean enabled) {
        allScenesEnabled.setValue(enabled);
        List<AutomationScene> currentScenes = scenes.getValue();
        if (currentScenes != null) {
            for (AutomationScene scene : currentScenes) {
                scene.setEnabled(enabled);
            }
            scenes.setValue(currentScenes);
        }
    }

    public void toggleScene(int position) {
        List<AutomationScene> currentScenes = scenes.getValue();
        if (currentScenes != null && position >= 0 && position < currentScenes.size()) {
            AutomationScene scene = currentScenes.get(position);
            scene.setEnabled(!scene.isEnabled());
            scenes.setValue(currentScenes);
        }
    }

    public void deleteScene(int position) {
        List<AutomationScene> currentScenes = scenes.getValue();
        if (currentScenes != null && position >= 0 && position < currentScenes.size()) {
            currentScenes.remove(position);
            scenes.setValue(currentScenes);
        }
    }

    public void exportScenes() {
        // Логика экспорта сцен
    }

    public void importScenes() {
        // Логика импорта сцен
    }

    public void clearAllScenes() {
        scenes.setValue(new ArrayList<>());
    }

    public static class AutomationScene {
        private String name;
        private String description;
        private boolean enabled;

        public AutomationScene(String name, String description, boolean enabled) {
            this.name = name;
            this.description = description;
            this.enabled = enabled;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
} 