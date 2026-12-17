package com.tu.launcher

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var appsAdapter: AppsAdapter
    private lateinit var appsGrid: RecyclerView
    private lateinit var emptyState: TextView
    private lateinit var searchField: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        appsGrid = findViewById(R.id.recyclerApps)
        appsGrid.layoutManager = GridLayoutManager(this, 4)
        appsAdapter = AppsAdapter(this) { appInfo ->
            val launchIntent = packageManager.getLaunchIntentForPackage(
                appInfo.activityInfo.packageName
            )
            if (launchIntent != null) startActivity(launchIntent)
        }
        appsGrid.adapter = appsAdapter

        searchField = findViewById(R.id.searchApps)
        emptyState = findViewById(R.id.emptyState)
        searchField.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                appsAdapter.filter(s?.toString().orEmpty())
                updateEmptyState()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    override fun onResume() {
        super.onResume()
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(launcherIntent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedWith(Comparator { first, second ->
                first.loadLabel(packageManager).toString().compareTo(
                    second.loadLabel(packageManager).toString(),
                    ignoreCase = true
                )
            })
        appsAdapter.setApps(apps)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val isEmpty = appsAdapter.itemCount == 0
        appsGrid.visibility = if (isEmpty) View.GONE else View.VISIBLE
        emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        if (isEmpty && searchField.text.isNotBlank()) {
            emptyState.setText(R.string.no_search_results)
        } else {
            emptyState.setText(R.string.no_apps)
        }
    }
}
