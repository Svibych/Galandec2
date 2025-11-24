package com.example.galandec.ui.pendant;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.galandec.R;
import com.example.galandec.databinding.FragmentPendantBinding;

import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

public class PendantFragment extends Fragment {
    private static final String TAG = "PendantFragment";
    private FragmentPendantBinding binding;
    private View root;
    private static final String SERVER_IP = "192.168.4.1";  // адрес точки доступа ESP
    private static final int SERVER_PORT = 5000;
    private Handler handler;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPendantBinding.inflate(inflater, container, false);
        root = binding.getRoot();

        // Настройка кнопок пневматики
        setupPneumaButton(root.findViewById(R.id.Pendant_Up_L), "Пневма_Л_вверх");
        setupPneumaButton(root.findViewById(R.id.pendant_Down_L), "Пневма_Л_вниз");
        setupPneumaButton(root.findViewById(R.id.Pendant_Up_R), "Пневма_П_вверх");
        setupPneumaButton(root.findViewById(R.id.pendant_Down_R), "Пневма_П_вниз");

        // Загрузка GIF
        ImageView gifImageView = root.findViewById(R.id.gifImageView);
        if (gifImageView != null) {
            Glide.with(this)
                    .asGif()
                    .load(R.raw.galandec)
                    .into(gifImageView);
        } else {
            Log.e(TAG, "gifImageView не найдена в layout");
        }

        return root;
    }

    private void setupPneumaButton(View button, String relayName) {
        Log.d(TAG, "Инициализация кнопки: " + relayName);
        if (button instanceof ToggleButton toggleButton) {
            toggleButton.setOnClickListener(v -> {
                Log.d(TAG, "Кнопка нажата: " + relayName);
                sendCommandToServer(relayName);
            });
        } else {
            Log.e(TAG, "Кнопка " + relayName + " не найдена или не является ToggleButton");
        }
    }

    private void sendCommandToServer(String command) {
        if (!isAdded() || getActivity() == null) {
            Log.d(TAG, "Фрагмент не прикреплен, команда не отправлена: " + command);
            return;
        }

        new Thread(() -> {
            try (Socket socket = new Socket(SERVER_IP, SERVER_PORT);
                 OutputStream outputStream = socket.getOutputStream()) {
                outputStream.write(command.getBytes());
                outputStream.flush();
                Log.d(TAG, "Команда отправлена на сервер: " + command);
                handler.post(() -> {
                    if (isAdded() && getActivity() != null) {
                        Toast.makeText(getActivity(), "Команда отправлена: " + command, Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                Log.e(TAG, "Ошибка при отправке команды: " + command, e);
                handler.post(() -> {
                    if (isAdded() && getActivity() != null) {
                        Toast.makeText(getActivity(), "Нет связи с сервером", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacksAndMessages(null);
        binding = null;
        root = null;
    }
}
