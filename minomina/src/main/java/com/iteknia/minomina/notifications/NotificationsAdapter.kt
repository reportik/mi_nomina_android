package com.iteknia.minomina.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.Notification
import org.joda.time.DateTime

class NotificationsAdapter(private val data: List<Notification>)
    : RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var dateTV: TextView = v.findViewById(R.id.dateTV)
        var titleTV: TextView = v.findViewById(R.id.titleTV)
        var msgTV: TextView = v.findViewById(R.id.msgTV)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val inflater = LayoutInflater.from(context)
        val todoView = inflater.inflate(R.layout.row_notification, parent, false)
        return ViewHolder(todoView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = data[position]

        val dateTV = holder.dateTV
        val titleTV = holder.titleTV
        val msgTV = holder.msgTV

        dateTV.text = DateTime(notification.createdDate).toString("dd/MM/YYYY HH:mm")
        titleTV.text = notification.title
        msgTV.text = notification.msg


    }

    override fun getItemCount(): Int {
        return data.size
    }

}