package com.example.mastercallapp;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {
    private List<Request> requests;
    private Context context;
    private RequestDbHelper dbHelper;

    public RequestAdapter(List<Request> requests, Context context, RequestDbHelper dbHelper) {
        this.requests = requests;
        this.context = context;
        this.dbHelper = dbHelper;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Request r = requests.get(position);
        holder.tvName.setText(r.getClientName());
        holder.tvPhone.setText(r.getPhone());
        holder.tvIssue.setText(r.getIssue());
        holder.tvStatus.setText(r.getStatus());
        holder.tvType.setText(r.getType());
        holder.tvDateTime.setText(r.getDate() + " " + r.getTime());

        // Цвет статуса
        int color = Color.GRAY;
        if ("принята".equals(r.getStatus())) color = Color.YELLOW;
        else if ("завершена".equals(r.getStatus())) color = Color.GREEN;
        holder.tvStatus.setTextColor(color);

        // Редактировать
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEditRequestActivity.class);
            intent.putExtra("request", r);
            if (context instanceof MainActivity) {
                ((MainActivity) context).startActivityForResult(intent, MainActivity.REQUEST_CODE_ADD_EDIT);
            } else {
                context.startActivity(intent);
            }
        });

        // Удалить
        holder.btnDelete.setOnClickListener(v -> {
            dbHelper.deleteRequest(r.getId());
            requests.remove(position);
            notifyItemRemoved(position);
            Toast.makeText(context, "Заявка удалена", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPhone, tvIssue, tvStatus, tvType, tvDateTime;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvIssue = itemView.findViewById(R.id.tvIssue);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvType = itemView.findViewById(R.id.tvType);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}