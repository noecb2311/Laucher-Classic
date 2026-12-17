package com.tu.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.view.inputmethod.EditorInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private static final String PREFERENCES = "launcher_preferences";
    private static final String KEY_ICON_THEME = "icon_theme";
    private static final String KEY_RETURN_TO_LAUNCHER = "return_to_launcher";
    private static final int THEME_COLORFUL = 0;
    private static final int THEME_LIGHT = 1;
    private static final int THEME_MONOCHROME = 2;

    private AppsAdapter appsAdapter;
    private GridView appsGrid;
    private EditText searchField;
    private TextView emptyState;
    private LinearLayout rootLayout;
    private LinearLayout searchContainer;
    private TextView settingsButton;
    private int iconTheme;
    private boolean returnToLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences preferences = getSharedPreferences(PREFERENCES, MODE_PRIVATE);
        iconTheme = preferences.getInt(KEY_ICON_THEME, THEME_COLORFUL);
        returnToLauncher = preferences.getBoolean(KEY_RETURN_TO_LAUNCHER, true);

        rootLayout = (LinearLayout) findViewById(R.id.rootLayout);
        searchContainer = (LinearLayout) findViewById(R.id.searchContainer);
        settingsButton = (TextView) findViewById(R.id.settingsButton);
        appsGrid = (GridView) findViewById(R.id.appsGrid);
        appsAdapter = new AppsAdapter(this);
        appsAdapter.setIconTheme(iconTheme);
        appsGrid.setAdapter(appsAdapter);
        appsGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                launchApp(appsAdapter.getItem(position));
            }
        });

        searchField = (EditText) findViewById(R.id.searchApps);
        emptyState = (TextView) findViewById(R.id.emptyState);
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showSettings();
            }
        });
        applyTheme();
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
        searchField.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = searchField.getText().toString().trim();
                if (!query.isEmpty()) {
                    Intent webSearch = new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))
                    );
                    startActivity(webSearch);
                }
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        final PackageManager packageManager = getPackageManager();
        List<ApplicationInfo> installedApps = packageManager.getInstalledApplications(0);
        List<AppInfo> launchableApps = new ArrayList<>();
        for (ApplicationInfo app : installedApps) {
            if (!getPackageName().equals(app.packageName) && app.enabled) {
                Intent launchIntent = packageManager.getLaunchIntentForPackage(app.packageName);
                if (launchIntent != null) {
                    launchableApps.add(new AppInfo(
                            app.packageName,
                            packageManager.getApplicationLabel(app).toString(),
                            packageManager.getApplicationIcon(app),
                            launchIntent
                    ));
                }
            }
        }
        Collections.sort(launchableApps, new Comparator<AppInfo>() {
            @Override
            public int compare(AppInfo first, AppInfo second) {
                return String.CASE_INSENSITIVE_ORDER.compare(first.label, second.label);
            }
        });

        appsAdapter.setApps(launchableApps);
        updateEmptyState();
    }

    private void launchApp(AppInfo app) {
        Intent launchIntent = new Intent(app.launchIntent);
        if (returnToLauncher) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        }
        startActivity(launchIntent);
    }

    private void showSettings() {
        final View dialogView = getLayoutInflater().inflate(R.layout.dialog_settings, null);
        final RadioGroup themeOptions = (RadioGroup) dialogView.findViewById(R.id.themeOptions);
        final CheckBox returnOption = (CheckBox) dialogView.findViewById(R.id.returnToLauncher);

        if (iconTheme == THEME_LIGHT) {
            themeOptions.check(R.id.themeLight);
        } else if (iconTheme == THEME_MONOCHROME) {
            themeOptions.check(R.id.themeMonochrome);
        } else {
            themeOptions.check(R.id.themeColorful);
        }
        returnOption.setChecked(returnToLauncher);

        new AlertDialog.Builder(this)
                .setTitle(R.string.settings_title)
                .setView(dialogView)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    int selectedTheme = themeOptions.getCheckedRadioButtonId();
                    if (selectedTheme == R.id.themeLight) {
                        iconTheme = THEME_LIGHT;
                    } else if (selectedTheme == R.id.themeMonochrome) {
                        iconTheme = THEME_MONOCHROME;
                    } else {
                        iconTheme = THEME_COLORFUL;
                    }
                    returnToLauncher = returnOption.isChecked();
                    getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit()
                            .putInt(KEY_ICON_THEME, iconTheme)
                            .putBoolean(KEY_RETURN_TO_LAUNCHER, returnToLauncher)
                            .apply();
                    appsAdapter.setIconTheme(iconTheme);
                    applyTheme();
                })
                .show();
    }

    private void applyTheme() {
        int backgroundColor;
        int searchColor;
        int iconBackgroundColor;
        int textColor;
        if (iconTheme == THEME_LIGHT) {
            backgroundColor = Color.rgb(245, 247, 250);
            searchColor = Color.WHITE;
            iconBackgroundColor = Color.rgb(229, 234, 241);
            textColor = Color.rgb(32, 33, 36);
        } else if (iconTheme == THEME_MONOCHROME) {
            backgroundColor = Color.rgb(18, 18, 18);
            searchColor = Color.rgb(40, 40, 40);
            iconBackgroundColor = Color.rgb(58, 58, 58);
            textColor = Color.WHITE;
        } else {
            backgroundColor = Color.rgb(20, 24, 32);
            searchColor = Color.rgb(39, 43, 52);
            iconBackgroundColor = Color.rgb(53, 62, 76);
            textColor = Color.WHITE;
        }

        rootLayout.setBackgroundColor(backgroundColor);
        GradientDrawable searchBackground = new GradientDrawable();
        searchBackground.setColor(searchColor);
        searchBackground.setCornerRadius(getResources().getDisplayMetrics().density * 24);
        searchContainer.setBackgroundDrawable(searchBackground);
        searchField.setTextColor(textColor);
        searchField.setHintTextColor(iconTheme == THEME_LIGHT
                ? Color.rgb(95, 99, 104) : Color.rgb(185, 190, 198));
        settingsButton.setTextColor(textColor);
        emptyState.setTextColor(iconTheme == THEME_LIGHT
                ? Color.rgb(95, 99, 104) : Color.rgb(185, 190, 198));
        appsAdapter.setPalette(iconBackgroundColor, textColor);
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
