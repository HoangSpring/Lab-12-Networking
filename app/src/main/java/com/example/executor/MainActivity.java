package com.example.executor;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    TextView tvText;
    Button btnLoad;
    ExecutorService executor;
    Handler handler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvText = findViewById(R.id.tv_text);
        btnLoad = findViewById(R.id.btn_load);

        // Khoi tao cac bien toan cuc
        executor = Executors.newSingleThreadExecutor();
        handler = new Handler(Looper.getMainLooper());

        btnLoad.setOnClickListener(v -> {
            tvText.setText("Đang tải dữ liệu...");
            loadPosts();
        });
    }

    private void loadPosts() {
        executor.execute(() -> {
            try {
                URL url = new URL("https://jsonplaceholder.typicode.com/posts");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    String line;
                    StringBuilder result = new StringBuilder();
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                    reader.close();

                    String json = result.toString();
                    Gson gson = new Gson();
                    Type type = new TypeToken<List<Post>>() {}.getType();
                    List<Post> posts = gson.fromJson(json, type);

                    handler.post(() -> {
                        if (posts != null) {
                            StringBuilder sb = new StringBuilder();
                            for (Post p : posts) {
                                sb.append("• ").append(p.getTitle()).append("\n\n");
                            }
                            tvText.setText(sb.toString());
                        }
                    });
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                handler.post(() -> tvText.setText("Lỗi: " + e.getMessage()));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}
