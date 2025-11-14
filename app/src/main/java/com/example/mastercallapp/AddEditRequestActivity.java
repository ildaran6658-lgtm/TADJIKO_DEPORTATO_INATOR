package com.example.mastercallapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditRequestActivity extends AppCompatActivity {
    private EditText etName, etPhone, etIssue;
    private Spinner spType, spStatus;
    private Button btnDate, btnTime;
    private RequestDbHelper dbHelper;
    private Request requestToEdit = null;
    private TextView tvDateTime;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateTimeRunnable;

    // Переменные для хранения даты и времени
    private int year, month, day, hour, minute;
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_request);

        // Инициализация TextView для даты и времени
        tvDateTime = findViewById(R.id.tvDateTime);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etIssue = findViewById(R.id.etIssue);
        spType = findViewById(R.id.spType);
        spStatus = findViewById(R.id.spStatus);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);

        dbHelper = new RequestDbHelper(this);

        // Настройка Spinner для типов заявок
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(this,
                R.array.request_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        // Настройка Spinner для статусов
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this,
                R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatus.setAdapter(statusAdapter);

        // Установка текущей даты и времени
        Calendar calendar = Calendar.getInstance();
        year = calendar.get(Calendar.YEAR);
        month = calendar.get(Calendar.MONTH);
        day = calendar.get(Calendar.DAY_OF_MONTH);
        hour = calendar.get(Calendar.HOUR_OF_DAY);
        minute = calendar.get(Calendar.MINUTE);

        // Обработчик выбора даты
        btnDate.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddEditRequestActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        this.year = year;
                        this.month = month;
                        this.day = dayOfMonth;
                        selectedDate = String.format(Locale.getDefault(), "%02d.%02d.%d", dayOfMonth, month + 1, year);
                        btnDate.setText(selectedDate);
                    },
                    year, month, day);
            datePickerDialog.show();
        });

        // Обработчик выбора времени
        btnTime.setOnClickListener(v -> {
            TimePickerDialog timePickerDialog = new TimePickerDialog(
                    AddEditRequestActivity.this,
                    (view, hourOfDay, minute) -> {
                        this.hour = hourOfDay;
                        this.minute = minute;
                        selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                        btnTime.setText(selectedTime);
                    },
                    hour, minute, true);
            timePickerDialog.show();
        });

        // Получаем данные из Intent
        Intent intent = getIntent();
        if (intent.hasExtra("request")) {
            requestToEdit = (Request) intent.getSerializableExtra("request");
            etName.setText(requestToEdit.getClientName());
            etPhone.setText(requestToEdit.getPhone());
            etIssue.setText(requestToEdit.getIssue());
            spStatus.setSelection(getStatusIndex(requestToEdit.getStatus()));
            spType.setSelection(getTypeIndex(requestToEdit.getType()));

            // Устанавливаем сохраненные дату и время
            if (requestToEdit.getDate() != null && !requestToEdit.getDate().isEmpty()) {
                selectedDate = requestToEdit.getDate();
                btnDate.setText(selectedDate);
            }

            if (requestToEdit.getTime() != null && !requestToEdit.getTime().isEmpty()) {
                selectedTime = requestToEdit.getTime();
                btnTime.setText(selectedTime);
            }
        }

        // Запуск обновления времени
        startDateTimeUpdates();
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

    private int getStatusIndex(String status) {
        String[] statuses = getResources().getStringArray(R.array.status_array);
        for (int i = 0; i < statuses.length; i++) {
            if (statuses[i].equals(status)) return i;
        }
        return 0;
    }

    private int getTypeIndex(String type) {
        String[] types = getResources().getStringArray(R.array.request_types);
        for (int i = 0; i < types.length; i++) {
            if (types[i].equals(type)) return i;
        }
        return 0;
    }

    public void onSaveClick(View view) {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String issue = etIssue.getText().toString().trim();
        String status = spStatus.getSelectedItem().toString();
        String type = spType.getSelectedItem().toString();

        // Проверка обязательных полей
        if (name.isEmpty() || phone.isEmpty() || issue.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        // Проверка выбора даты и времени
        if (selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Выберите дату и время", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Request req = new Request(name, phone, issue, status, type, selectedDate, selectedTime);
            long result;

            if (requestToEdit != null) {
                req.setId(requestToEdit.getId());
                result = dbHelper.updateRequest(req);
                if (result > 0) {
                    Toast.makeText(this, "Заявка успешно обновлена", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    throw new Exception("Ошибка обновления заявки");
                }
            } else {
                result = dbHelper.insertRequest(req);
                if (result > 0) {
                    Toast.makeText(this, "Заявка успешно создана", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    throw new Exception("Ошибка создания заявки");
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e("AddEditRequest", "Ошибка сохранения заявки", e);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(updateTimeRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(updateTimeRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateTimeRunnable);
    }
}