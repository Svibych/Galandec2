package com.example.galandec.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.galandec.R;

import java.io.OutputStream;
import java.net.Socket;

public class AlarmControlFragment extends Fragment {

    private static final String ESP8266_IP = "192.168.4.3";
    private static final int ESP8266_PORT = 5000;
    private static final String PREFS_NAME = "RelayStates";
    private static final String TAG = "AlarmControlFragment";
    private static final String CAMERA_IP = "192.168.1.7";
    private static final String CAMERA_STREAM_URL = "http://" + CAMERA_IP + "/mjpegstream";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_alarm_control, container, false);

        WebView cameraWebView = view.findViewById(R.id.cameraWebView);

        WebSettings webSettings = cameraWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webSettings.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.SINGLE_COLUMN);
        cameraWebView.setInitialScale(1);

        cameraWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                Log.d(TAG, "Loading stream...");
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                Log.d(TAG, "Stream loaded");
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    Log.e(TAG, "WebView error: " + error.getErrorCode() + " - " + error.getDescription());
                }
                requireActivity().runOnUiThread(() -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Toast.makeText(requireContext(), "Ошибка загрузки потока: " + error.getDescription(), Toast.LENGTH_LONG).show();
                    }
                    new Handler(Looper.getMainLooper()).postDelayed(() -> loadCameraStream(cameraWebView), 1000);
                });
            }
        });

        // Загружаем HTML с растянутым MJPEG-потоком
        loadCameraStream(cameraWebView);

        Button lockControlButton = view.findViewById(R.id.lockControlButton);
        Button doorUpButton = view.findViewById(R.id.doorUpButton);
        Button doorDownButton = view.findViewById(R.id.doorDownButton);
        Button powerButton = view.findViewById(R.id.powerButton);

        SharedPreferences sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        lockControlButton.setSelected(sharedPreferences.getBoolean("toggle_замки", false));
        doorUpButton.setSelected(sharedPreferences.getBoolean("toggle_Задняя_дв_вверх", false));
        doorDownButton.setSelected(sharedPreferences.getBoolean("toggle_Задняя_дв_вниз", false));
        powerButton.setSelected(sharedPreferences.getBoolean("toggle_масса", false));

        lockControlButton.setOnClickListener(v -> {
            boolean currentState = sharedPreferences.getBoolean("toggle_замки", false);
            boolean newState = !currentState;
            sendCommand("toggle_замки");
            sharedPreferences.edit().putBoolean("toggle_замки", newState).apply();
            lockControlButton.setSelected(newState);
            Toast.makeText(requireContext(), newState ? "Замки включены" : "Замки выключены", Toast.LENGTH_SHORT).show();
        });

        doorUpButton.setOnClickListener(v -> {
            sendCommand("toggle_Задняя_дв_вверх");
            sharedPreferences.edit().putBoolean("toggle_Задняя_дв_вверх", true).apply();
            doorUpButton.setSelected(true);
            Toast.makeText(requireContext(), "Дверь поднимается", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                sharedPreferences.edit().putBoolean("toggle_Задняя_дв_вверх", false).apply();
                doorUpButton.setSelected(false);
            }, 40000);
        });

        doorDownButton.setOnClickListener(v -> {
            sendCommand("toggle_Задняя_дв_вниз");
            sharedPreferences.edit().putBoolean("toggle_Задняя_дв_вниз", true).apply();
            doorDownButton.setSelected(true);
            Toast.makeText(requireContext(), "Дверь опускается", Toast.LENGTH_SHORT).show();
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                sharedPreferences.edit().putBoolean("toggle_Задняя_дв_вниз", false).apply();
                doorDownButton.setSelected(false);
            }, 40000);
        });

        powerButton.setOnClickListener(v -> {
            boolean currentState = sharedPreferences.getBoolean("toggle_масса", false);
            boolean newState = !currentState;
            sendCommand("toggle_масса");
            sharedPreferences.edit().putBoolean("toggle_масса", newState).apply();
            powerButton.setSelected(newState);
            Toast.makeText(requireContext(), newState ? "Масса включена" : "Масса выключена", Toast.LENGTH_SHORT).show();
        });

        return view;
    }

    private void loadCameraStream(WebView webView) {
        String html = "<html><head><style>" +
                "body, html { margin: 0; padding: 0; height: 100%; overflow: hidden; }" +
                "img { width: 100%; height: 100%; object-fit: cover; }" +
                "</style></head><body>" +
                "<img src='" + CAMERA_STREAM_URL + "'/>" +
                "</body></html>";
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
    }

    private void sendCommand(String command) {
        new Thread(() -> {
            try (Socket socket = new Socket(ESP8266_IP, ESP8266_PORT);
                 OutputStream outputStream = socket.getOutputStream()) {
                outputStream.write(command.getBytes());
                outputStream.flush();
                Log.d(TAG, "Sent command: " + command);
            } catch (Exception e) {
                Log.e(TAG, "Ошибка отправки команды: " + command, e);
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Ошибка подключения к ESP8266", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
