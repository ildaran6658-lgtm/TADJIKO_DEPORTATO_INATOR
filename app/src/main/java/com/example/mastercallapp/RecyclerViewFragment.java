package com.example.mastercallapp;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.Serializable;
import java.util.List;

public class RecyclerViewFragment extends Fragment {
    private static final String ARG_REQUESTS = "requests";
    private static final String ARG_POSITION = "position";
    private List<Request> requests;
    private RequestDbHelper dbHelper;
    private RequestAdapter adapter;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private int position;

    public static RecyclerViewFragment newInstance(List<Request> requests, RequestDbHelper dbHelper, int position) {
        RecyclerViewFragment fragment = new RecyclerViewFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_REQUESTS, (Serializable) requests);
        args.putInt(ARG_POSITION, position);
        fragment.dbHelper = dbHelper;
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            requests = (List<Request>) getArguments().getSerializable(ARG_REQUESTS);
            position = getArguments().getInt(ARG_POSITION);
            Log.d("RecyclerViewFragment", "Получено заявок: " + (requests != null ? requests.size() : 0));
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recycler_view, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        emptyView = view.findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Инициализация адаптера
        adapter = new RequestAdapter(requests, getContext(), dbHelper);
        recyclerView.setAdapter(adapter);

        // Проверка на пустой список
        updateEmptyViewVisibility();

        return view;
    }

    private void updateEmptyViewVisibility() {
        if (requests == null || requests.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // Метод для обновления данных извне
    public void updateRequests(List<Request> newRequests) {
        if (requests != null && adapter != null) {
            requests.clear();
            requests.addAll(newRequests);
            adapter.notifyDataSetChanged();
            updateEmptyViewVisibility();
            Log.d("RecyclerViewFragment", "Обновлено заявок: " + requests.size());
        }
    }

    // Метод для принудительного обновления данных
    public void refreshData(List<Request> newRequests) {
        if (recyclerView != null && adapter != null && requests != null) {
            requests.clear();
            requests.addAll(newRequests);
            adapter.notifyDataSetChanged();
            updateEmptyViewVisibility();
            Log.d("RecyclerViewFragment", "Данные обновлены для позиции " + position + ": " + requests.size());
        }
    }

    public int getPosition() {
        return position;
    }
}