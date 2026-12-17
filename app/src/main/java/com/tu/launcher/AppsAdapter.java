package com.tu.launcher;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.LruCache;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AppsAdapter extends BaseAdapter {
    private final Context context;
    private final List<AppInfo> allApps = new ArrayList<>();
    private final List<AppInfo> visibleApps = new ArrayList<>();
    private final LruCache<String, Drawable> iconCache = new LruCache<>(32);
    private final Set<String> selectedPackages = new HashSet<>();
    private String currentQuery = "";
    private boolean favoritesConfigured;
    private int iconTheme;
    private int iconBackgroundColor = 0xff353e4c;
    private int textColor = 0xffffffff;

    public AppsAdapter(Context context) {
        this.context = context;
    }

    public void setApps(List<AppInfo> apps) {
        allApps.clear();
        allApps.addAll(apps);
        filter(currentQuery);
    }

    public void setHomeSelection(Set<String> packages, boolean configured) {
        selectedPackages.clear();
        selectedPackages.addAll(packages);
        favoritesConfigured = configured;
        filter(currentQuery);
    }

    public void setIconTheme(int iconTheme) {
        this.iconTheme = iconTheme;
        notifyDataSetChanged();
    }

    public void setPalette(int iconBackgroundColor, int textColor) {
        this.iconBackgroundColor = iconBackgroundColor;
        this.textColor = textColor;
        notifyDataSetChanged();
    }

    public void filter(String query) {
        currentQuery = query;
        visibleApps.clear();
        String normalizedQuery = query.trim().toLowerCase(Locale.getDefault());
        for (AppInfo app : allApps) {
            boolean showOnHome = !favoritesConfigured
                    || normalizedQuery.length() > 0
                    || selectedPackages.contains(app.packageName);
            boolean matchesQuery = normalizedQuery.length() == 0
                    || app.label.toLowerCase(Locale.getDefault()).contains(normalizedQuery);
            if (showOnHome && matchesQuery) {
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
    public AppInfo getItem(int position) {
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

        AppInfo app = getItem(position);
        GradientDrawable iconBackground = new GradientDrawable();
        iconBackground.setColor(iconBackgroundColor);
        iconBackground.setCornerRadius(
                context.getResources().getDisplayMetrics().density * 13
        );
        holder.icon.setBackgroundDrawable(iconBackground);
        holder.icon.setImageDrawable(makeCenteredIcon(app));
        holder.name.setText(app.label);
        holder.name.setTextColor(textColor);
        return row;
    }

    private Drawable makeCenteredIcon(AppInfo app) {
        String cacheKey = app.packageName + ":" + iconTheme;
        Drawable cached = iconCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        int size = (int) (context.getResources().getDisplayMetrics().density * 64);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Rect originalBounds = new Rect(app.icon.getBounds());
        int inset = (int) (context.getResources().getDisplayMetrics().density * 7);
        app.icon.setBounds(inset, inset, size - inset, size - inset);
        app.icon.draw(canvas);
        app.icon.setBounds(originalBounds);
        Drawable centeredIcon = new BitmapDrawable(context.getResources(), bitmap);
        iconCache.put(cacheKey, centeredIcon);
        return centeredIcon;
    }

    private static class ViewHolder {
        ImageView icon;
        TextView name;
    }
}
