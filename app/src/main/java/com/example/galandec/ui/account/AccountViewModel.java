package com.example.galandec.ui.account;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class AccountViewModel extends ViewModel {

    private MutableLiveData<Boolean> isLoggedIn;
    private MutableLiveData<String> userName;
    private MutableLiveData<String> userEmail;

    public AccountViewModel() {
        isLoggedIn = new MutableLiveData<>(false);
        userName = new MutableLiveData<>("");
        userEmail = new MutableLiveData<>("");
    }

    public LiveData<Boolean> isLoggedIn() {
        return isLoggedIn;
    }

    public LiveData<String> getUserName() {
        return userName;
    }

    public LiveData<String> getUserEmail() {
        return userEmail;
    }

    public void login() {
        // Здесь должна быть логика входа в аккаунт
        isLoggedIn.setValue(true);
        userName.setValue("Пользователь");
        userEmail.setValue("user@example.com");
    }

    public void logout() {
        // Здесь должна быть логика выхода из аккаунта
        isLoggedIn.setValue(false);
        userName.setValue("");
        userEmail.setValue("");
    }

    public void register() {
        // Логика регистрации
    }

    public void forgotPassword() {
        // Логика восстановления пароля
    }

    public void editProfile() {
        // Логика редактирования профиля
    }

    public void syncData() {
        // Логика синхронизации данных
    }

    public void backupData() {
        // Логика резервного копирования
    }

    public void restoreData() {
        // Логика восстановления данных
    }
} 