package com.tu.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.EditorInfo;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {
    private static final String PREFERENCES = "launcher_preferences";
    private static final String KEY_ICON_THEME = "icon_theme";
    private static final String KEY_RETURN_TO_LAUNCHER = "return_to_launcher";
    private static final String KEY_SELECTED_APPS = "selected_apps";
    private static final String KEY_FAVORITES_CONFIGURED = "favorites_configured";
    private static final String TAG = "ClassicLauncher";
    private static final int THEME_COLORFUL = 0;
    private static final int THEME_LIGHT = 1;
    private static final int THEME_MONOCHROME = 2;
    private static final int REQUEST_VOICE_SEARCH = 1;

    private AppsAdapter appsAdapter;
    private GridView appsGrid;
    private EditText searchField;
    private TextView emptyState;
    private LinearLayout rootLayout;
    private LinearLayout searchContainer;
    private TextView settingsButton;
    private View googleSearchButton;
    private View chooseAppsButton;
    private ImageView voiceSearchButton;
    private List<AppInfo> availableApps = new ArrayList<>();
    private final java.util.Set<String> selectedApps = new java.util.HashSet<>();
    private boolean favoritesConfigured;
    private int iconTheme;
    private boolean returnToLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences preferences = getSharedPreferences(PREFERENCES, MODE_PRIVATE);
        iconTheme = preferences.getInt(KEY_ICON_THEME, THEME_COLORFUL);
        returnToLauncher = preferences.getBoolean(KEY_RETURN_TO_LAUNCHER, true);
        selectedApps.addAll(preferences.getStringSet(KEY_SELECTED_APPS, new java.util.HashSet<String>()));
        favoritesConfigured = preferences.getBoolean(KEY_FAVORITES_CONFIGURED, false);

        rootLayout = (LinearLayout) findViewById(R.id.rootLayout);
        searchContainer = (LinearLayout) findViewById(R.id.searchContainer);
        settingsButton = (TextView) findViewById(R.id.settingsButton);
        googleSearchButton = findViewById(R.id.googleSearchButton);
        chooseAppsButton = findViewById(R.id.chooseAppsButton);
        voiceSearchButton = (ImageView) findViewById(R.id.voiceSearchButton);
        appsGrid = (GridView) findViewById(R.id.appsGrid);
        appsAdapter = new AppsAdapter(this);
        appsAdapter.setIconTheme(iconTheme);
        appsAdapter.setHomeSelection(selectedApps, favoritesConfigured);
        appsGrid.setAdapter(appsAdapter);
        appsGrid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                launchApp(appsAdapter.getItem(position));
            }
        });

        searchField = (EditText) findViewById(R.id.searchApps);
        searchField.setFocusable(true);
        searchField.setFocusableInTouchMode(true);
        searchField.setClickable(true);
        searchField.setOnClickListener(view -> focusSearchField());
        searchContainer.setOnClickListener(view -> focusSearchField());
        emptyState = (TextView) findViewById(R.id.emptyState);
        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showSettings();
            }
        });
        googleSearchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openGoogleSearch();
            }
        });
        chooseAppsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showAppPicker();
            }
        });
        voiceSearchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startVoiceSearch();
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
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                openGoogleSearch();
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
                Intent launchIntent = findLaunchIntent(packageManager, app);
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

        availableApps = launchableApps;
        appsAdapter.setApps(launchableApps);
        appsAdapter.setHomeSelection(selectedApps, favoritesConfigured);
        updateEmptyState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_VOICE_SEARCH
                && resultCode == RESULT_OK
                && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                searchField.setText(results.get(0));
            }
        }
    }

    private Intent findLaunchIntent(PackageManager packageManager, ApplicationInfo app) {
        Intent launchIntent = packageManager.getLaunchIntentForPackage(app.packageName);
        if (launchIntent != null) {
            return launchIntent;
        }

        Intent mainIntent = new Intent(Intent.ACTION_MAIN);
        mainIntent.setPackage(app.packageName);
        List<ResolveInfo> mainActivities = packageManager.queryIntentActivities(mainIntent, 0);
        for (ResolveInfo resolved : mainActivities) {
            ActivityInfo activity = resolved.activityInfo;
            if (activity != null && activity.enabled && activity.exported) {
                return new Intent(Intent.ACTION_MAIN).setClassName(app.packageName, activity.name);
            }
        }

        try {
            PackageInfo packageInfo = packageManager.getPackageInfo(
                    app.packageName,
                    PackageManager.GET_ACTIVITIES
            );
            if (packageInfo.activities != null) {
                for (ActivityInfo activity : packageInfo.activities) {
                    if (activity.enabled && activity.exported) {
                        return new Intent(Intent.ACTION_MAIN)
                                .setClassName(app.packageName, activity.name);
                    }
                }
            }
        } catch (PackageManager.NameNotFoundException exception) {
            Log.w(TAG, "Installed package disappeared while reading its activities: "
                    + app.packageName, exception);
        }
        return null;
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

    private void showAppPicker() {
        final Map<String, Boolean> checkedApps = new HashMap<>();
        for (int i = 0; i < availableApps.size(); i++) {
            AppInfo app = availableApps.get(i);
            checkedApps.put(app.packageName,
                    !favoritesConfigured || selectedApps.contains(app.packageName));
        }

        LinearLayout pickerContent = new LinearLayout(this);
        pickerContent.setOrientation(LinearLayout.VERTICAL);
        int sidePadding = (int) (16 * getResources().getDisplayMetrics().density);
        pickerContent.setPadding(sidePadding, 0, sidePadding, 0);

        EditText appSearch = new EditText(this);
        appSearch.setSingleLine(true);
        appSearch.setHint(R.string.search_installed_apps);
        appSearch.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        pickerContent.addView(appSearch, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) (48 * getResources().getDisplayMetrics().density)
        ));

        Button toggleAll = new Button(this);
        toggleAll.setText(R.string.toggle_all_apps);
        pickerContent.addView(toggleAll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        AppPickerAdapter pickerAdapter = new AppPickerAdapter(availableApps, checkedApps);
        ListView appList = new ListView(this);
        appList.setAdapter(pickerAdapter);
        appList.setVerticalScrollBarEnabled(true);
        appList.setItemsCanFocus(false);
        appList.setOnItemClickListener((parent, view, position, id) -> {
            AppInfo app = pickerAdapter.getItem(position);
            checkedApps.put(app.packageName, !Boolean.TRUE.equals(
                    checkedApps.get(app.packageName)
            ));
            pickerAdapter.notifyDataSetChanged();
        });
        int scrollHeight = (int) (getResources().getDisplayMetrics().heightPixels * 0.45f);
        pickerContent.addView(appList, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, scrollHeight
        ));

        appSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                pickerAdapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        toggleAll.setOnClickListener(view -> {
            pickerAdapter.toggleAll();
        });

        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_apps_title)
                .setView(pickerContent)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    selectedApps.clear();
                    for (int i = 0; i < availableApps.size(); i++) {
                        if (Boolean.TRUE.equals(checkedApps.get(availableApps.get(i).packageName))) {
                            selectedApps.add(availableApps.get(i).packageName);
                        }
                    }
                    favoritesConfigured = true;
                    getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit()
                            .putStringSet(KEY_SELECTED_APPS, new java.util.HashSet<>(selectedApps))
                            .putBoolean(KEY_FAVORITES_CONFIGURED, true)
                            .apply();
                    appsAdapter.setHomeSelection(selectedApps, favoritesConfigured);
                    updateEmptyState();
                })
                .show();
    }

    private void focusSearchField() {
        searchField.requestFocus();
        searchField.setSelection(searchField.length());
        searchField.post(() -> {
            InputMethodManager inputMethodManager =
                    (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                inputMethodManager.showSoftInput(
                        searchField,
                        InputMethodManager.SHOW_IMPLICIT
                );
            }
        });
    }

    private final class AppPickerAdapter extends BaseAdapter {
        private final List<AppInfo> allApps;
        private final List<AppInfo> filteredApps = new ArrayList<>();
        private final Map<String, Boolean> checkedApps;

        AppPickerAdapter(List<AppInfo> apps, Map<String, Boolean> checkedApps) {
            this.allApps = new ArrayList<>(apps);
            this.filteredApps.addAll(apps);
            this.checkedApps = checkedApps;
        }

        void filter(String query) {
            String normalizedQuery = query.trim().toLowerCase(java.util.Locale.getDefault());
            filteredApps.clear();
            for (AppInfo app : allApps) {
                if (app.label.toLowerCase(java.util.Locale.getDefault()).contains(normalizedQuery)
                        || app.packageName.toLowerCase(java.util.Locale.getDefault())
                        .contains(normalizedQuery)) {
                    filteredApps.add(app);
                }
            }
            notifyDataSetChanged();
        }

        void toggleAll() {
            boolean selectAll = false;
            for (Boolean checked : checkedApps.values()) {
                if (!Boolean.TRUE.equals(checked)) {
                    selectAll = true;
                    break;
                }
            }
            for (AppInfo app : allApps) {
                checkedApps.put(app.packageName, selectAll);
            }
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return filteredApps.size();
        }

        @Override
        public AppInfo getItem(int position) {
            return filteredApps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, android.view.ViewGroup parent) {
            CheckedTextView row = convertView instanceof CheckedTextView
                    ? (CheckedTextView) convertView
                    : (CheckedTextView) getLayoutInflater().inflate(
                            android.R.layout.simple_list_item_multiple_choice,
                            parent,
                            false
                    );
            AppInfo app = getItem(position);
            row.setText(app.label);
            row.setTextSize(15);
            row.setMinHeight((int) (52 * getResources().getDisplayMetrics().density));
            row.setCompoundDrawablePadding((int) (8 * getResources().getDisplayMetrics().density));
            Drawable icon = app.icon.getConstantState() == null
                    ? app.icon : app.icon.getConstantState().newDrawable().mutate();
            int iconSize = (int) (36 * getResources().getDisplayMetrics().density);
            icon.setBounds(0, 0, iconSize, iconSize);
            row.setCompoundDrawables(icon, null, null, null);
            row.setChecked(Boolean.TRUE.equals(checkedApps.get(app.packageName)));
            return row;
        }
    }

    private void openGoogleSearch() {
        String query = searchField.getText().toString().trim();
        String url = query.isEmpty()
                ? "https://www.google.com/"
                : "https://www.google.com/search?q=" + Uri.encode(query);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.google_search_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void startVoiceSearch() {
        Intent voiceSearch = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        voiceSearch.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        voiceSearch.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_search_prompt));
        try {
            startActivityForResult(voiceSearch, REQUEST_VOICE_SEARCH);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.voice_search_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void applyTheme() {
        int backgroundColor;
        int searchColor;
        int iconBackgroundColor;
        int textColor;
        if (iconTheme == THEME_LIGHT) {
            backgroundColor = Color.rgb(245, 247, 250);
            searchColor = Color.WHITE;
            iconBackgroundColor = Color.rgb(245, 245, 245);
            textColor = Color.rgb(32, 33, 36);
        } else if (iconTheme == THEME_MONOCHROME) {
            backgroundColor = Color.rgb(18, 18, 18);
            searchColor = Color.rgb(40, 40, 40);
            iconBackgroundColor = Color.rgb(58, 58, 58);
            textColor = Color.WHITE;
        } else {
            backgroundColor = Color.BLACK;
            searchColor = Color.WHITE;
            iconBackgroundColor = Color.WHITE;
            textColor = Color.WHITE;
        }

        rootLayout.setBackgroundColor(backgroundColor);
        GradientDrawable searchBackground = new GradientDrawable();
        searchBackground.setColor(searchColor);
        searchBackground.setCornerRadius(getResources().getDisplayMetrics().density * 24);
        searchContainer.setBackgroundDrawable(searchBackground);
        int searchTextColor = iconTheme == THEME_MONOCHROME ? Color.WHITE : Color.rgb(32, 33, 36);
        searchField.setTextColor(searchTextColor);
        searchField.setHintTextColor(Color.rgb(95, 99, 104));
        voiceSearchButton.setColorFilter(iconTheme == THEME_MONOCHROME
                ? Color.WHITE : Color.rgb(95, 99, 104));
        settingsButton.setTextColor(textColor);
        emptyState.setTextColor(iconTheme == THEME_LIGHT
                ? Color.rgb(95, 99, 104) : Color.rgb(185, 190, 198));
        appsAdapter.setPalette(iconBackgroundColor, textColor);
    }

    private void updateEmptyState() {
        boolean isEmpty = appsAdapter.getCount() == 0;
        appsGrid.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        if (isEmpty && favoritesConfigured && searchField.getText().length() == 0) {
            emptyState.setText(R.string.no_selected_apps);
        } else if (isEmpty && searchField.getText().length() > 0) {
            emptyState.setText(R.string.no_search_results);
        } else {
            emptyState.setText(R.string.no_apps);
        }
    }
}
