package com.example.galandec.ui.equipment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.galandec.R;
import com.example.galandec.databinding.FragmentEquipmentBinding;

import java.io.OutputStream;
import java.net.Socket;

public class EquipmentFragment extends Fragment {

    private FragmentEquipmentBinding binding;
    private static final String RASPBERRY_IP = "192.168.4.3"; // 1IP Raspberry Pi
    private static final int RASPBERRY_PORT = 5000;
    private static final String RASPBERRY1_IP = "192.168.4.1"; // 2IP Raspberry Pi
    private static final int RASPBERRY1_PORT = 5000;
    private static final String RASPBERRY2_IP = "192.168.4.6"; // 3IP Raspberry Pi
    private static final int RASPBERRY2_PORT = 5000;
    private static final String PREFS_NAME = "RelayStates"; // Имя для SharedPreferences
    private static final long HOLD_DELAY = 1000; // Время удержания для паузы (1 секунда)
    private static final long DOUBLE_CLICK_TIME_DELTA = 300; // Время для двойного нажатия (300 мс)
    private static final String TAG = "EquipmentFragment"; // Для логов

    private Handler handler;
    private Runnable stopRunnable;
    private boolean isHolding; // Флаг для отслеживания удержания
    private long lastClickTime; // Время последнего нажатия
    private boolean waitingForSecondClick; // Флаг ожидания второго нажатия

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        EquipmentViewModel equipmentViewModel =
                new ViewModelProvider(this).get(EquipmentViewModel.class);

        binding = FragmentEquipmentBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Инициализация Handler для обработки удержания и двойного нажатия
        handler = new Handler(Looper.getMainLooper());
        isHolding = false;
        lastClickTime = 0;
        waitingForSecondClick = false;

        // Настройка кнопок
        setupToggleButtonForBed(root, R.id.Bed, RASPBERRY2_IP, RASPBERRY2_PORT); // Диван-кровать
        setupToggleButton(root, R.id.Pump, "toggleRelay_1", RASPBERRY2_IP, RASPBERRY2_PORT); // Насос
        setupToggleButton(root, R.id.Heater, "toggle_Отопитель_б", RASPBERRY1_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.Ventilation, "toggle_Приточный_б", RASPBERRY_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.Compressor, "toggle_Компрессор", RASPBERRY1_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.Fan_L, "toggle_Вент_п", RASPBERRY_IP, RASPBERRY_PORT);
        setupToggleButton(root, R.id.Fan_R, "toggle_Вент_л", RASPBERRY_IP, RASPBERRY_PORT);

        return root;
    }

    private void setupToggleButton(View view, int toggleButtonId, String command, String ip, int port) {
        ToggleButton toggleButton = view.findViewById(toggleButtonId);

        // Загружаем сохранённое состояние
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isChecked = sharedPreferences.getBoolean(command, false);
        toggleButton.setChecked(isChecked);

        // Обработчик переключений
        toggleButton.setOnCheckedChangeListener((buttonView, isChecked1) -> {
            // Сохраняем состояние
            sharedPreferences.edit().putBoolean(command, isChecked1).apply();

            // Отправляем команду
            sendCommand(ip, port, command);
        });
    }

    private void setupToggleButtonForBed(View view, int toggleButtonId, String ip, int port) {
        ToggleButton toggleButton = view.findViewById(toggleButtonId);
        SharedPreferences sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Загружаем начальное состояние (0: оба выключены, 1: relay1, 2: relay2)
        final int currentState = sharedPreferences.getInt("bedRelayState", 0);
        toggleButton.setChecked(currentState != 0); // Checked если хотя бы одно реле включено
        Log.d(TAG, "Initial bedRelayState: " + currentState + ", toggleRelay_1: " +
                sharedPreferences.getBoolean("toggleRelay_1", false) + ", toggleRelay_2: " +
                sharedPreferences.getBoolean("toggleRelay_2", false));

        // Runnable для выключения обоих реле (пауза)
        stopRunnable = () -> {
            isHolding = true; // Устанавливаем флаг удержания
            Log.d(TAG, "Long press: Pausing actuator (both relays OFF)");
            sendCommand(ip, port, "toggleRelay_1_off");
            sendCommand(ip, port, "toggleRelay_2_off");
            sharedPreferences.edit()
                    .putInt("bedRelayState", 0)
                    .putBoolean("toggleRelay_1", false)
                    .putBoolean("toggleRelay_2", false)
                    .apply();
            toggleButton.setChecked(false);
            waitingForSecondClick = false; // Сбрасываем ожидание второго нажатия
            Log.d(TAG, "After pause: bedRelayState: 0, toggleRelay_1: false, toggleRelay_2: false");
        };

        // Обработчик нажатий и удержания
        toggleButton.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    Log.d(TAG, "Button pressed down");
                    isHolding = false; // Сбрасываем флаг удержания
                    handler.postDelayed(stopRunnable, HOLD_DELAY);
                    return true;

                case MotionEvent.ACTION_UP:
                    // Отменяем удержание, если кнопка отпущена раньше
                    handler.removeCallbacks(stopRunnable);

                    // Обрабатываем короткое нажатие, только если не было удержания
                    if (!isHolding && event.getEventTime() - event.getDownTime() < HOLD_DELAY) {
                        long clickTime = System.currentTimeMillis();
                        toggleButton.performClick(); // Вызываем клик вручную

                        if (waitingForSecondClick && (clickTime - lastClickTime) <= DOUBLE_CLICK_TIME_DELTA) {
                            // Двойное нажатие: включаем toggleRelay_2, выключаем toggleRelay_1
                            Log.d(TAG, "Double click detected: Switching to state 2");
                            sendCommand(ip, port, "toggleRelay_1_on");
                            sendCommand(ip, port, "toggleRelay_2_off");
                            sharedPreferences.edit()
                                    .putInt("bedRelayState", 2)
                                    .putBoolean("toggleRelay_1", false)
                                    .putBoolean("toggleRelay_2", true)
                                    .apply();
                            toggleButton.setChecked(true);
                            waitingForSecondClick = false;
                        } else {
                            // Одинарное нажатие: включаем toggleRelay_1, выключаем toggleRelay_2
                            Log.d(TAG, "Single click detected: Switching to state 1");
                            sendCommand(ip, port, "toggleRelay_2_on");
                            sendCommand(ip, port, "toggleRelay_1_off");
                            sharedPreferences.edit()
                                    .putInt("bedRelayState", 1)
                                    .putBoolean("toggleRelay_1", true)
                                    .putBoolean("toggleRelay_2", false)
                                    .apply();
                            toggleButton.setChecked(true);
                            waitingForSecondClick = true;
                            lastClickTime = clickTime;
                            // Сбрасываем флаг ожидания второго нажатия после 300 мс
                            handler.postDelayed(() -> waitingForSecondClick = false, DOUBLE_CLICK_TIME_DELTA);
                        }
                    }
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(stopRunnable);
                    isHolding = false;
                    waitingForSecondClick = false;
                    Log.d(TAG, "Button press cancelled");
                    return true;
            }
            return false;
        });
    }

    private void sendCommand(String ip, int port, String command) {
        new Thread(() -> {
            try (Socket socket = new Socket(ip, port);
                 OutputStream outputStream = socket.getOutputStream()) {
                outputStream.write(command.getBytes());
                outputStream.flush();
                Log.d(TAG, "Sent command: " + command);
            } catch (Exception e) {
                Log.e(TAG, "Error sending command: " + command, e);
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null); // Очистка Handler
        binding = null;
    }
}