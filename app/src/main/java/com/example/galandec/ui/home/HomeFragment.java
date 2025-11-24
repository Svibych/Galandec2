package com.example.galandec.ui.home;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.galandec.R;
import com.example.galandec.databinding.FragmentHomeBinding;
import com.example.galandec.ui.AlarmControlFragment;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private ViewPager2 viewPager;
    private static final String TEMP_SENSOR_IP = "192.168.1.105"; // IP для Dallas18 датчика
    private OkHttpClient client;
    private Handler mainHandler;
    private boolean isFragmentAttached = false;
    private static final String CHANNEL_ID = "MotionDetectionChannel";
    private static final int NOTIFICATION_ID = 1;
    private static final int REQUEST_NOTIFICATION_PERMISSION = 100;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("HomeFragment", "onCreate: Инициализация фрагмента");
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build();
        mainHandler = new Handler(Looper.getMainLooper());
        createNotificationChannel();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        Log.d("HomeFragment", "onCreateView: Инициализация фрагмента");
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        if (getActivity() != null) {
            viewPager = getActivity().findViewById(R.id.viewPager);
        } else {
            Log.e("HomeFragment", "getActivity() возвращает null");
        }

        // Проверка привязки temp_sens_out_value6
        if (binding.tempSensOutValue6 == null) {
            Log.e("HomeFragment", "Ошибка: tempSensOutValue6 равен null. Проверяйте ID в fragment_home.xml");
        } else {
            Log.d("HomeFragment", "Элемент tempSensOutValue6 найден, ID: " + binding.tempSensOutValue6.getId());
            binding.tempSensOutValue6.setVisibility(View.GONE);
        }

        // Проверка остальных сенсоров
        if (binding.tempSensIn == null || binding.tempSensInValue6 == null ||
                binding.voltSens6 == null || binding.voltSensValue6 == null ||
                binding.gasSens6 == null || binding.gasSensValue6 == null) {
            Log.e("HomeFragment", "Один или несколько элементов сенсоров равны null");
        } else {
            Log.d("HomeFragment", "Остальные элементы сенсоров найдены");
            binding.tempSensIn.setVisibility(View.GONE);
            binding.tempSensInValue6.setVisibility(View.GONE);
            binding.voltSens6.setVisibility(View.GONE);
            binding.voltSensValue6.setVisibility(View.GONE);
            binding.gasSens6.setVisibility(View.GONE);
            binding.gasSensValue6.setVisibility(View.GONE);
        }

        // Меню
        if (binding.menuButton != null) {
            binding.menuButton.setOnClickListener(this::showPopupMenu);
        } else {
            Log.e("HomeFragment", "menuButton равен null");
        }

        // Кнопки переключения вкладок
        if (binding.LightingButton != null) {
            binding.LightingButton.setOnClickListener(v -> {
                if (viewPager != null) viewPager.setCurrentItem(1);
            });
        } else {
            Log.e("HomeFragment", "LightingButton равен null");
        }

        if (binding.TechnicButton != null) {
            binding.TechnicButton.setOnClickListener(v -> {
                if (viewPager != null) viewPager.setCurrentItem(2);
            });
        } else {
            Log.e("HomeFragment", "TechnicButton равен null");
        }

        if (binding.PendantButton != null) {
            binding.PendantButton.setOnClickListener(v -> {
                if (viewPager != null) viewPager.setCurrentItem(3);
            });
        } else {
            Log.e("HomeFragment", "PendantButton равен null");
        }

        // Кнопка Alarm открывает AlarmControlFragment
        if (binding.AlarmButton != null) {
            binding.AlarmButton.setOnClickListener(v -> {
                Fragment alarmFragment = new AlarmControlFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, alarmFragment)
                        .addToBackStack(null)
                        .commit();
            });
        } else {
            Log.e("HomeFragment", "AlarmButton равен null");
        }

        isFragmentAttached = true;
        // Запуск fetchTemperatureData после полной инициализации
        mainHandler.post(() -> {
            Log.d("HomeFragment", "Запуск fetchTemperatureData");
            fetchTemperatureData();
        });

        return root;
    }

    private void showPopupMenu(View v) {
        PopupMenu popup = new PopupMenu(requireContext(), v);
        popup.getMenuInflater().inflate(R.menu.home_menu, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_automation) {
                Fragment automationFragment = new com.example.galandec.ui.automation.AutomationFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, automationFragment)
                        .addToBackStack(null)
                        .commit();
                return true;
            } else if (itemId == R.id.action_settings) {
                Fragment settingsFragment = new com.example.galandec.ui.settings.SettingsFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, settingsFragment)
                        .addToBackStack(null)
                        .commit();
                return true;
            } else if (itemId == R.id.action_account) {
                Fragment accountFragment = new com.example.galandec.ui.account.AccountFragment();
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, accountFragment)
                        .addToBackStack(null)
                        .commit();
                return true;
            } else if (itemId == R.id.action_help) {
                Toast.makeText(requireContext(), "Справка", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.action_feedback) {
                Toast.makeText(requireContext(), "Отзыв", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d("HomeFragment", "onDestroyView: Фрагмент уничтожен");
        isFragmentAttached = false;
        mainHandler.removeCallbacksAndMessages(null);
        client.dispatcher().cancelAll();
        binding = null;
    }

    // Запрос температуры с Dallas18
    private void fetchTemperatureData() {
        if (!isFragmentAttached) {
            Log.d("HomeFragment", "fetchTemperatureData: Фрагмент не прикреплен");
            return;
        }

        Log.d("HomeFragment", "Отправка запроса на http://" + TEMP_SENSOR_IP + "/temp");
        Request request = new Request.Builder()
                .url("http://" + TEMP_SENSOR_IP + "/temp")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                if (!isFragmentAttached) return;
                Log.e("HomeFragment", "Ошибка запроса температуры: " + e.getMessage());
                mainHandler.post(() -> {
                    if (isAdded() && binding != null && binding.tempSensOutValue6 != null) {
                        binding.tempSensOutValue6.setText("Темп. недоступна");
                        binding.tempSensOutValue6.setVisibility(View.VISIBLE);
                        Log.d("HomeFragment", "UI обновлено: Темп. недоступна");
                    } else {
                        Log.e("HomeFragment", "binding или tempSensOutValue6 равны null, температура не отображена");
                    }
                    if (isAdded()) {
                        Toast.makeText(requireContext(), "Ошибка связи с сервером температуры", Toast.LENGTH_SHORT).show();
                    }
                });
                mainHandler.postDelayed(() -> fetchTemperatureData(), 10000); // Увеличен интервал до 10 сек
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!isFragmentAttached) return;
                Log.d("HomeFragment", "Температура, код ответа: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    final String tempStr = response.body().string().trim();
                    Log.d("HomeFragment", "Температура, получено: " + tempStr);
                    mainHandler.post(() -> {
                        if (isAdded() && binding != null && binding.tempSensOutValue6 != null) {
                            try {
                                // Проверка формата ответа
                                if (tempStr.equals("nan")) {
                                    binding.tempSensOutValue6.setText("Ошибка чтения");
                                } else {
                                    Float.parseFloat(tempStr);
                                    binding.tempSensOutValue6.setText(tempStr + " °C");
                                }
                                binding.tempSensOutValue6.setVisibility(View.VISIBLE);
                                Log.d("HomeFragment", "UI обновлено: " + tempStr);
                            } catch (NumberFormatException e) {
                                Log.e("HomeFragment", "Некорректный формат температуры: " + tempStr);
                                binding.tempSensOutValue6.setText("Ошибка формата");
                                binding.tempSensOutValue6.setVisibility(View.VISIBLE);
                            }
                        } else {
                            Log.e("HomeFragment", "binding или tempSensOutValue6 равны null, температура не отображена");
                        }
                    });
                } else {
                    Log.e("HomeFragment", "Температура, ошибка ответа: " + response.message());
                    mainHandler.post(() -> {
                        if (isAdded() && binding != null && binding.tempSensOutValue6 != null) {
                            binding.tempSensOutValue6.setText("Ошибка чтения");
                            binding.tempSensOutValue6.setVisibility(View.VISIBLE);
                            Log.d("HomeFragment", "UI обновлено: Ошибка чтения");
                        } else {
                            Log.e("HomeFragment", "binding или tempSensOutValue6 равны null, температура не отображена");
                        }
                    });
                }
                mainHandler.postDelayed(() -> fetchTemperatureData(), 10000); // Увеличен интервал до 10 сек
            }
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Motion Detection Channel";
            String description = "Channel for motion detection notifications";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = requireActivity().getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void sendNotification(String message) {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestNotificationPermission();
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                .setSmallIcon(R.drawable.galandec)
                .setContentTitle("Сигнализация")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(requireContext());
        try {
            notificationManager.notify(NOTIFICATION_ID, builder.build());
        } catch (SecurityException e) {
            Log.e("HomeFragment", "SecurityException: " + e.getMessage());
            Toast.makeText(requireContext(), "Ошибка отправки уведомления", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATION_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(requireContext(), "Разрешение на уведомления предоставлено", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Разрешение на уведомления отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }
}