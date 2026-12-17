package com.tu.launcher

import android.content.Context
import android.content.pm.ResolveInfo
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppsAdapter(
    private val context: Context,
    private val onClick: (ResolveInfo) -> Unit
) : RecyclerView.Adapter<AppsAdapter.ViewHolder>() {

    private var allApps: List<ResolveInfo> = emptyList()
    private var visibleApps: List<ResolveInfo> = emptyList()
    private var currentQuery: String = ""

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val icon: ImageView = v.findViewById(R.id.iconApp)
        val name: TextView = v.findViewById(R.id.nameApp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(context).inflate(R.layout.item_app, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = visibleApps[position]
        holder.icon.setImageDrawable(app.loadIcon(context.packageManager))
        holder.name.text = app.loadLabel(context.packageManager)
        holder.itemView.setOnClickListener { onClick(app) }
    }

    override fun getItemCount() = visibleApps.size

    fun setApps(apps: List<ResolveInfo>) {
        allApps = apps
        filter(currentQuery)
    }

    fun filter(query: String) {
        currentQuery = query
        visibleApps = if (query.isBlank()) {
            allApps
        } else {
            allApps.filter {
                it.loadLabel(context.packageManager).toString().contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
}
