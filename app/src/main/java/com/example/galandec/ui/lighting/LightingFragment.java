package com.example.galandec.ui.lighting;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ToggleButton;
import android.util.Log; // Добавлен импорт для логирования

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

import com.example.galandec.R;
import com.example.galandec.databinding.FragmentLightingBinding;

import java.io.OutputStream;
import java.net.Socket;

public class LightingFragment extends Fragment {

    private FragmentLightingBinding binding;
    private static final String RASPBERRY_IP = "192.168.4.3"; // IP Raspberry Pi
    private static final int RASPBERRY_PORT = 5000;
    private static final String RASPBERRY1_IP = "192.168.4.6"; // IP Wemos D1 Mini
    private static final int RASPBERRY1_PORT = 5000;

    private static final String RASPBERRY2_IP = "192.168.4.1"; // 3IP Raspberry Pi
    private static final int RASPBERRY2_PORT = 5000;
    private static final String PREFS_NAME = "RelayStates"; // Название для SharedPreferences
    private static final String TAG = "LightingFragment"; // Тег для логов

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        LightingViewModel lightingViewModel =
                new ViewModelProvider((ViewModelStoreOwner) this).get(LightingViewModel.class);

        binding = FragmentLightingBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Настройка кнопок с логированием
        setupToggleButton(root, R.id.left_light, "toggle_Улица_Л", RASPBERRY_IP, RASPBERRY1_PORT);
        setupToggleButton(root, R.id.right_light, "toggle_Улица_П", RASPBERRY_IP, RASPBERRY1_PORT);
        setupToggleButton(root, R.id.searchlight, "toggle_Улица_Балка", RASPBERRY_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.marquise, "toggle_Маркиза", RASPBERRY_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.atmospheric_button, "toggle_Салон_Периметр", RASPBERRY_IP, RASPBERRY1_PORT);
        setupToggleButton(root, R.id.working_area, "toggleRelay_4", RASPBERRY1_IP, RASPBERRY_PORT); // Кухня для Wemos
        setupToggleButton(root, R.id.upper_illumimation, "toggle_Кухня_1", RASPBERRY2_IP, RASPBERRY_PORT); // Кухня для Raspberry Pi

        // Загрузка сохраненного состояния кнопок
        loadButtonStates(root);

        return root;
    }

    // Метод для установки слушателя на кнопку с передачей команды и логированием
    private void setupToggleButton(View view, int toggleButtonId, String command, String ip, int port) {
        ToggleButton toggleButton = view.findViewById(toggleButtonId);
        if (toggleButton != null) {
            // Восстанавливаем сохраненное состояние кнопки
            toggleButton.setChecked(getButtonState(toggleButton.getId()));

            toggleButton.setOnClickListener(v -> {
                Log.i(TAG, "Button " + getResources().getResourceEntryName(toggleButtonId) +
                        " clicked, sending command: " + command + " to " + ip + ":" + port);
                sendCommandToServer(command, ip, port);
                saveButtonState(toggleButton.getId(), toggleButton.isChecked()); // Сохранение состояния
            });
        } else {
            Log.w(TAG, "ToggleButton with ID " + toggleButtonId + " not found");
        }
    }

    // Метод для отправки команды на сервер с логированием ошибок
    private void sendCommandToServer(String command, String ip, int port) {
        new Thread(() -> {
            try (Socket socket = new Socket(ip, port);
                 OutputStream outputStream = socket.getOutputStream()) {
                outputStream.write(command.getBytes());
                outputStream.flush();
                Log.d(TAG, "Command " + command + " successfully sent to " + ip + ":" + port);
            } catch (Exception e) {
                Log.e(TAG, "Failed to send command " + command + " to " + ip + ":" + port, e);
                e.printStackTrace();
            }
        }).start();
    }

    // Метод для сохранения состояния кнопки
    private void saveButtonState(int buttonId, boolean state) {
        SharedPreferences preferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("ButtonState_" + buttonId, state);
        editor.apply();
        Log.d(TAG, "Saved state for button " + getResources().getResourceEntryName(buttonId) + ": " + state);
    }

    // Метод для получения сохраненного состояния кнопки
    private boolean getButtonState(int buttonId) {
        SharedPreferences preferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean state = preferences.getBoolean("ButtonState_" + buttonId, false); // false - значение по умолчанию
        Log.d(TAG, "Loaded state for button " + getResources().getResourceEntryName(buttonId) + ": " + state);
        return state;
    }

    // Метод для загрузки всех сохраненных состояний кнопок при запуске фрагмента
    private void loadButtonStates(View view) {
        ToggleButton leftLight = view.findViewById(R.id.left_light);
        if (leftLight != null) leftLight.setChecked(getButtonState(R.id.left_light));

        ToggleButton rightLight = view.findViewById(R.id.right_light);
        if (rightLight != null) rightLight.setChecked(getButtonState(R.id.right_light));

        ToggleButton searchlight = view.findViewById(R.id.searchlight);
        if (searchlight != null) searchlight.setChecked(getButtonState(R.id.searchlight));

        ToggleButton marquise = view.findViewById(R.id.marquise);
        if (marquise != null) marquise.setChecked(getButtonState(R.id.marquise));

        ToggleButton atmosphericButton = view.findViewById(R.id.atmospheric_button);
        if (atmosphericButton != null) atmosphericButton.setChecked(getButtonState(R.id.atmospheric_button));

        ToggleButton kitchen1 = view.findViewById(R.id.working_area);
        if (kitchen1 != null) kitchen1.setChecked(getButtonState(R.id.working_area));

        ToggleButton kitchen2 = view.findViewById(R.id.upper_illumimation);
        if (kitchen2 != null) kitchen2.setChecked(getButtonState(R.id.upper_illumimation));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}