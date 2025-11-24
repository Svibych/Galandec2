package com.example.galandec.ui.settings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SettingsViewModel extends ViewModel {

    private MutableLiveData<Boolean> notificationsEnabled;
    private MutableLiveData<Boolean> soundEnabled;
    private MutableLiveData<Boolean> vibrationEnabled;
    private MutableLiveData<Boolean> autoUpdateEnabled;

    public SettingsViewModel() {
        notificationsEnabled = new MutableLiveData<>(true);
        soundEnabled = new MutableLiveData<>(true);
        vibrationEnabled = new MutableLiveData<>(true);
        autoUpdateEnabled = new MutableLiveData<>(false);
    }

    public LiveData<Boolean> getNotificationsEnabled() {
        return notificationsEnabled;
    }

    public LiveData<Boolean> getSoundEnabled() {
        return soundEnabled;
    }

    public LiveData<Boolean> getVibrationEnabled() {
        return vibrationEnabled;
    }

    public LiveData<Boolean> getAutoUpdateEnabled() {
        return autoUpdateEnabled;
    }

    public void setNotificationsEnabled(boolean enabled) {
        notificationsEnabled.setValue(enabled);
    }

    public void setSoundEnabled(boolean enabled) {
        soundEnabled.setValue(enabled);
    }

    public void setVibrationEnabled(boolean enabled) {
        vibrationEnabled.setValue(enabled);
    }

    public void setAutoUpdateEnabled(boolean enabled) {
        autoUpdateEnabled.setValue(enabled);
    }

    public void clearCache() {
        // Логика очистки кэша
    }

    public void exportData() {
        // Логика экспорта данных
    }

    public void resetSettings() {
        notificationsEnabled.setValue(true);
        soundEnabled.setValue(true);
        vibrationEnabled.setValue(true);
        autoUpdateEnabled.setValue(false);
    }

    public void showAbout() {
        // Логика показа информации о приложении
    }
} 