package com.tu.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private AppsAdapter appsAdapter;
    private GridView appsGrid;
    private EditText searchField;
    private TextView emptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        appsGrid = (GridView) findViewById(R.id.appsGrid);
        appsAdapter = new AppsAdapter(this);
        appsGrid.setAdapter(appsAdapter);
        appsGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                launchApp(appsAdapter.getItem(position));
            }
        });

        searchField = (EditText) findViewById(R.id.searchApps);
        emptyState = (TextView) findViewById(R.id.emptyState);
        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                appsAdapter.filter(s.toString());
                updateEmptyState();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        final PackageManager packageManager = getPackageManager();
        List<ResolveInfo> apps = packageManager.queryIntentActivities(launcherIntent, 0);
        List<ResolveInfo> userApps = new ArrayList<>();
        for (ResolveInfo app : apps) {
            if (app.activityInfo != null && !getPackageName().equals(app.activityInfo.packageName)) {
                userApps.add(app);
            }
        }
        Collections.sort(userApps, new Comparator<ResolveInfo>() {
            @Override
            public int compare(ResolveInfo first, ResolveInfo second) {
                return String.CASE_INSENSITIVE_ORDER.compare(
                        first.loadLabel(packageManager).toString(),
                        second.loadLabel(packageManager).toString()
                );
            }
        });

        appsAdapter.setApps(userApps);
        updateEmptyState();
    }

    private void launchApp(ResolveInfo app) {
        Intent launchIntent = new Intent(Intent.ACTION_MAIN);
        launchIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        launchIntent.setClassName(app.activityInfo.packageName, app.activityInfo.name);
        startActivity(launchIntent);
    }

    private void updateEmptyState() {
        boolean isEmpty = appsAdapter.getCount() == 0;
        appsGrid.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty && searchField.getText().length() > 0) {
            emptyState.setText(R.string.no_search_results);
        } else {
            emptyState.setText(R.string.no_apps);
        }
    }
}
