package com.tu.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.recyclerApps)
        recycler.layoutManager = GridLayoutManager(this, 4)

        val pm: PackageManager = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(intent, 0)
        recycler.adapter = AppsAdapter(this, apps) { appInfo ->
            val launch = pm.getLaunchIntentForPackage(appInfo.activityInfo.packageName)
            if (launch != null) startActivity(launch)
        }

        findViewById<Button>(R.id.btnElegir).setOnClickListener {
            // De momento no hace nada, luego lo conectamos
        }
    }
}
