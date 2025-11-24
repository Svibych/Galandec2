package com.example.galandec.ui.sensors;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.galandec.databinding.FragmentSensorsBinding;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SensorsFragment extends Fragment {

    private FragmentSensorsBinding binding;
    private static final String WEMOS_IP = "192.168.1.197";
    private OkHttpClient client;
    private Handler mainHandler;
    private boolean isFragmentAttached = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSensorsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        fetchSensorData();
        isFragmentAttached = true;
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        isFragmentAttached = false;
        mainHandler.removeCallbacksAndMessages(null);
        client.dispatcher().cancelAll();
        binding = null;
    }

    private void fetchSensorData() {
        if (!isFragmentAttached) return;

        Request request = new Request.Builder()
                .url("http://" + WEMOS_IP)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (!isFragmentAttached) return;

                Log.e("SensorsFragment", "Ошибка подключения: " + e.getMessage());
                mainHandler.post(() -> {
                    if (isAdded() && getActivity() != null) {
                        Toast.makeText(getActivity(), "Нет связи с сервером", Toast.LENGTH_SHORT).show();
                        // Обновление UI, если есть элементы
                    }
                });
                scheduleNextFetch();
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!isFragmentAttached) return;

                mainHandler.post(() -> {
                    if (isAdded() && getActivity() != null) {
                        if (response.isSuccessful() && response.body() != null) {
                            try {
                                String result = response.body().string();
                                Log.d("SensorsFragment", "Ответ от Wemos: " + result);
                                // Обработка данных
                            } catch (IOException e) {
                                Log.e("SensorsFragment", "Ошибка обработки ответа: " + e.getMessage());
                            }
                        } else {
                            Log.e("SensorsFragment", "Код ответа сервера: " + response.code());
                        }
                    }
                });
                scheduleNextFetch();
            }
        });
    }

    private void scheduleNextFetch() {
        if (!isFragmentAttached) return;

        mainHandler.postDelayed(this::fetchSensorData, 2000);
    }
}