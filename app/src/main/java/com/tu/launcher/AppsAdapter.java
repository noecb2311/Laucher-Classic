package com.tu.launcher;

import android.content.Context;
import android.content.pm.ResolveInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AppsAdapter extends BaseAdapter {
    private final Context context;
    private final List<ResolveInfo> allApps = new ArrayList<>();
    private final List<ResolveInfo> visibleApps = new ArrayList<>();
    private String currentQuery = "";

    public AppsAdapter(Context context) {
        this.context = context;
    }

    public void setApps(List<ResolveInfo> apps) {
        allApps.clear();
        allApps.addAll(apps);
        filter(currentQuery);
    }

    public void filter(String query) {
        currentQuery = query;
        visibleApps.clear();
        String normalizedQuery = query.trim().toLowerCase(Locale.getDefault());
        for (ResolveInfo app : allApps) {
            String label = app.loadLabel(context.getPackageManager()).toString();
            if (normalizedQuery.length() == 0
                    || label.toLowerCase(Locale.getDefault()).contains(normalizedQuery)) {
                visibleApps.add(app);
            }
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return visibleApps.size();
    }

    @Override
    public ResolveInfo getItem(int position) {
        return visibleApps.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        ViewHolder holder;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false);
            holder = new ViewHolder();
            holder.icon = (ImageView) row.findViewById(R.id.iconApp);
            holder.name = (TextView) row.findViewById(R.id.nameApp);
            row.setTag(holder);
        } else {
            holder = (ViewHolder) row.getTag();
        }

        ResolveInfo app = getItem(position);
        holder.icon.setImageDrawable(app.loadIcon(context.getPackageManager()));
        holder.name.setText(app.loadLabel(context.getPackageManager()));
        return row;
    }

    private static class ViewHolder {
        ImageView icon;
        TextView name;
    }
}
