package com.example.mastercallapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextView tvDateTime;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateTimeRunnable;
    private RequestDbHelper dbHelper;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private List<Request> allRequests = new ArrayList<>();
    private RequestsPagerAdapter adapter;
    public static final int REQUEST_CODE_ADD_EDIT = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация TextView для даты и времени
        tvDateTime = findViewById(R.id.tvDateTime);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        dbHelper = new RequestDbHelper(this);

        // Загрузка всех заявок
        loadAllRequests();

        // Настройка ViewPager2 с адаптером
        adapter = new RequestsPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Настройка TabLayout с ViewPager2
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("Бытовая техника");
                            break;
                        case 1:
                            tab.setText("Компьютеры");
                            break;
                        case 2:
                            tab.setText("Мастер на дом");
                            break;
                        case 3:
                            tab.setText("Все заявки");
                            break;
                    }
                }
        ).attach();

        // Настройка кнопок
        findViewById(R.id.btnAdd).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditRequestActivity.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_EDIT);
        });

        findViewById(R.id.btnStats).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, StatisticsActivity.class));
        });

        // Запуск обновления времени
        startDateTimeUpdates();
    }

    private void loadAllRequests() {
        try {
            allRequests = dbHelper.getAllRequests();
            Log.d("MainActivity", "Загружено заявок: " + allRequests.size());
            for (Request req : allRequests) {
                Log.d("MainActivity", "Заявка: " + req.toString());
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Ошибка загрузки заявок", e);
            Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
        }
    }

    private void startDateTimeUpdates() {
        updateTimeRunnable = new Runnable() {
            @Override
            public void run() {
                updateDateTime();
                handler.postDelayed(this, 1000); // Обновление каждую секунду
            }
        };
        handler.post(updateTimeRunnable);
    }

    private void updateDateTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault());
        String currentDateAndTime = sdf.format(new Date());
        tvDateTime.setText(currentDateAndTime);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_EDIT && resultCode == RESULT_OK) {
            // Принудительно обновляем данные
            loadAllRequests();

            // Обновляем все фрагменты
            updateAllFragments();

            // Переключаемся на вкладку со всеми заявками
            viewPager.setCurrentItem(3);

            Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateAllFragments() {
        for (int i = 0; i < adapter.getItemCount(); i++) {
            updateFragmentAtPosition(i);
        }
    }

    private void updateFragmentAtPosition(int position) {
        String tag = "f" + position;
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(tag);
        if (fragment instanceof RecyclerViewFragment) {
            ((RecyclerViewFragment) fragment).refreshData(filterRequestsByType(position));
        }
    }

    private List<Request> filterRequestsByType(int position) {
        List<Request> filteredRequests = new ArrayList<>();

        switch (position) {
            case 0:
                for (Request req : allRequests) {
                    if ("Ремонт бытовой техники".equals(req.getType())) {
                        filteredRequests.add(req);
                    }
                }
                break;
            case 1:
                for (Request req : allRequests) {
                    if ("Ремонт компьютеров".equals(req.getType())) {
                        filteredRequests.add(req);
                    }
                }
                break;
            case 2:
                for (Request req : allRequests) {
                    if ("Вызов мастера на дом".equals(req.getType())) {
                        filteredRequests.add(req);
                    }
                }
                break;
            case 3:
                filteredRequests.addAll(allRequests);
                break;
        }

        return filteredRequests;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Принудительно обновляем все данные
        loadAllRequests();

        // Обновляем адаптер
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        // Обновляем все видимые фрагменты
        updateAllFragments();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(updateTimeRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateTimeRunnable);
    }

    // Адаптер для ViewPager2
    private class RequestsPagerAdapter extends FragmentStateAdapter {
        public RequestsPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);
        }

        @Override
        public int getItemCount() {
            return 4; // 3 типа заявок + все заявки
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            List<Request> filteredRequests = filterRequestsByType(position);
            return RecyclerViewFragment.newInstance(filteredRequests, dbHelper, position);
        }
    }

    public List<Request> getAllRequests() {
        return allRequests;
    }
}