package com.example.myapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import java.util.List;

public class AppointmentAdapter extends ArrayAdapter<Appointment> {
    private int resourceLayout;
    private Context mContext;
    private OnActionClickListener listener;

    public interface OnActionClickListener {
        void onApprove(int id);
        void onReject(int id);
    }

    public AppointmentAdapter(@NonNull Context context, int resource, @NonNull List<Appointment> objects, OnActionClickListener listener) {
        super(context, resource, objects);
        this.resourceLayout = resource;
        this.mContext = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            LayoutInflater vi = LayoutInflater.from(mContext);
            v = vi.inflate(resourceLayout, null);
        }

        Appointment p = getItem(position);

        if (p != null) {
            TextView tt1 = v.findViewById(R.id.tvItemDate);
            TextView tt2 = v.findViewById(R.id.tvItemTime);
            TextView tt3 = v.findViewById(R.id.tvItemClient);
            TextView tt4 = v.findViewById(R.id.tvItemService);
            TextView tt5 = v.findViewById(R.id.tvItemCost);
            TextView tt6 = v.findViewById(R.id.tvItemStatus);
            LinearLayout actions = v.findViewById(R.id.layoutActions);

            if (tt1 != null) tt1.setText(p.date);
            if (tt2 != null) tt2.setText(p.time);
            if (tt3 != null) tt3.setText("Клиент: " + p.clientName);
            if (tt4 != null) tt4.setText("Услуга: " + p.serviceName);
            if (tt5 != null) tt5.setText(p.cost + " ₽");
            
            if (tt6 != null) {
                if (p.status == 0) tt6.setText("⏳ Ожидает");
                else if (p.status == 1) tt6.setText("✅ Одобрено");
                else tt6.setText("❌ Отклонено");
            }

            if (actions != null) {
                if (p.status == 0 && listener != null) {
                    actions.setVisibility(View.VISIBLE);
                    v.findViewById(R.id.btnApprove).setOnClickListener(view -> listener.onApprove(p.id));
                    v.findViewById(R.id.btnReject).setOnClickListener(view -> listener.onReject(p.id));
                } else {
                    actions.setVisibility(View.GONE);
                }
            }
        }

        return v;
    }
}

class Appointment {
    int id;
    String date;
    String time;
    String clientName;
    String serviceName;
    int cost;
    int status;

    public Appointment(int id, String date, String time, String clientName, String serviceName, int cost, int status) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.clientName = clientName;
        this.serviceName = serviceName;
        this.cost = cost;
        this.status = status;
    }
}
