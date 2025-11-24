package com.example.galandec.ui.account;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.galandec.databinding.FragmentAccountBinding;

public class AccountFragment extends Fragment {

    private FragmentAccountBinding binding;
    private AccountViewModel accountViewModel;

    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        accountViewModel = new ViewModelProvider(this).get(AccountViewModel.class);
        binding = FragmentAccountBinding.inflate(inflater, container, false);

        setupAccount();
        return binding.getRoot();
    }

    private void setupAccount() {
        // Кнопка входа/выхода
        binding.buttonLoginLogout.setOnClickListener(v -> {
            if (accountViewModel.isLoggedIn().getValue()) {
                accountViewModel.logout();
                updateUI(false);
                Toast.makeText(getContext(), "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
            } else {
                accountViewModel.login();
                updateUI(true);
                Toast.makeText(getContext(), "Вы вошли в аккаунт", Toast.LENGTH_SHORT).show();
            }
        });

        // Кнопка регистрации
        binding.buttonRegister.setOnClickListener(v -> {
            accountViewModel.register();
            Toast.makeText(getContext(), "Регистрация", Toast.LENGTH_SHORT).show();
        });

        // Кнопка восстановления пароля
        binding.buttonForgotPassword.setOnClickListener(v -> {
            accountViewModel.forgotPassword();
            Toast.makeText(getContext(), "Восстановление пароля", Toast.LENGTH_SHORT).show();
        });

        // Кнопка редактирования профиля
        binding.buttonEditProfile.setOnClickListener(v -> {
            accountViewModel.editProfile();
            Toast.makeText(getContext(), "Редактирование профиля", Toast.LENGTH_SHORT).show();
        });

        // Кнопка синхронизации
        binding.buttonSync.setOnClickListener(v -> {
            accountViewModel.syncData();
            Toast.makeText(getContext(), "Синхронизация данных", Toast.LENGTH_SHORT).show();
        });

        // Кнопка резервного копирования
        binding.buttonBackup.setOnClickListener(v -> {
            accountViewModel.backupData();
            Toast.makeText(getContext(), "Резервное копирование", Toast.LENGTH_SHORT).show();
        });

        // Кнопка восстановления
        binding.buttonRestore.setOnClickListener(v -> {
            accountViewModel.restoreData();
            Toast.makeText(getContext(), "Восстановление данных", Toast.LENGTH_SHORT).show();
        });

        // Наблюдаем за состоянием входа
        accountViewModel.isLoggedIn().observe(getViewLifecycleOwner(), this::updateUI);
    }

    private void updateUI(boolean isLoggedIn) {
        if (isLoggedIn) {
            binding.buttonLoginLogout.setText("Выйти");
            binding.buttonRegister.setVisibility(View.GONE);
            binding.buttonForgotPassword.setVisibility(View.GONE);
            binding.buttonEditProfile.setVisibility(View.VISIBLE);
            binding.buttonSync.setVisibility(View.VISIBLE);
            binding.buttonBackup.setVisibility(View.VISIBLE);
            binding.buttonRestore.setVisibility(View.VISIBLE);
            binding.textViewUserInfo.setVisibility(View.VISIBLE);
            binding.textViewUserInfo.setText("Пользователь: " + accountViewModel.getUserName().getValue());
        } else {
            binding.buttonLoginLogout.setText("Войти");
            binding.buttonRegister.setVisibility(View.VISIBLE);
            binding.buttonForgotPassword.setVisibility(View.VISIBLE);
            binding.buttonEditProfile.setVisibility(View.GONE);
            binding.buttonSync.setVisibility(View.GONE);
            binding.buttonBackup.setVisibility(View.GONE);
            binding.buttonRestore.setVisibility(View.GONE);
            binding.textViewUserInfo.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 