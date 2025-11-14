package com.example.mastercallapp;

import android.os.Bundle;
import android.util.Log;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class StatisticsActivity extends AppCompatActivity {
    private RequestDbHelper dbHelper;
    private TextView tvTotal, tvInProgress, tvCompleted;
    private RecyclerView recyclerViewCompleted, recyclerViewInProgress;
    private RequestAdapter completedAdapter, inProgressAdapter;
    private List<Request> allRequests = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Инициализация
        dbHelper = new RequestDbHelper(this);
        tvTotal = findViewById(R.id.tvTotal);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvCompleted = findViewById(R.id.tvCompleted);
        recyclerViewCompleted = findViewById(R.id.recyclerViewCompleted);
        recyclerViewInProgress = findViewById(R.id.recyclerViewInProgress);

        loadStatistics();
    }

    private void loadStatistics() {
        // Загружаем ВСЕ заявки из базы данных
        allRequests = dbHelper.getAllRequests();
        Log.d("StatisticsActivity", "Загружено заявок: " + allRequests.size());

        // Выводим все заявки в лог для отладки
        for (Request req : allRequests) {
            Log.d("StatisticsActivity", "Заявка: " + req.toString());
        }

        int total = allRequests.size();
        int completed = 0, inProgress = 0;

        // Фильтрация
        List<Request> completedRequests = new ArrayList<>();
        List<Request> inProgressRequests = new ArrayList<>();

        for (Request r : allRequests) {
            if ("завершена".equals(r.getStatus())) {
                completed++;
                completedRequests.add(r);
            } else {
                inProgress++;
                inProgressRequests.add(r);
            }
        }

        // Обновление текста
        tvTotal.setText("Всего заявок: " + total);
        tvInProgress.setText("В работе: " + inProgress);
        tvCompleted.setText("Завершено: " + completed);

        // Адаптеры
        completedAdapter = new RequestAdapter(completedRequests, this, dbHelper);
        inProgressAdapter = new RequestAdapter(inProgressRequests, this, dbHelper);

        // Настройка LayoutManager с учетом вложенной прокрутки
        recyclerViewCompleted.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewInProgress.setLayoutManager(new LinearLayoutManager(this));

        // Отключение вложенной прокрутки для корректного отображения всех элементов
        recyclerViewCompleted.setNestedScrollingEnabled(false);
        recyclerViewInProgress.setNestedScrollingEnabled(false);

        // Установка фиксированного размера для оптимизации производительности
        recyclerViewCompleted.setHasFixedSize(true);
        recyclerViewInProgress.setHasFixedSize(true);

        recyclerViewCompleted.setAdapter(completedAdapter);
        recyclerViewInProgress.setAdapter(inProgressAdapter);

        // Принудительное обновление высоты RecyclerView
        updateRecyclerViewHeight(recyclerViewCompleted, completedRequests.size());
        updateRecyclerViewHeight(recyclerViewInProgress, inProgressRequests.size());
    }

    private void updateRecyclerViewHeight(RecyclerView recyclerView, int itemCount) {
        // Это поможет корректно отобразить все элементы в RecyclerView
        ViewGroup.LayoutParams params = recyclerView.getLayoutParams();
        if (itemCount > 0) {
            // Приблизительная высота одного элемента (100dp)
            int itemHeightDp = 120;
            float density = getResources().getDisplayMetrics().density;
            int heightPx = (int) (itemHeightDp * density * itemCount);
            params.height = Math.min(heightPx, (int) (getResources().getDisplayMetrics().heightPixels * 0.4));
        } else {
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        }
        recyclerView.setLayoutParams(params);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновление данных при возвращении на экран
        allRequests = dbHelper.getAllRequests();
        loadStatistics();
    }
}