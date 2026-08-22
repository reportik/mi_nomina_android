package com.iteknia.minomina.notifications

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.Notification
import org.joda.time.DateTime

class NotificationsAdapter(
    private val data: MutableList<Notification>
) : RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val dateTV: TextView = v.findViewById(R.id.dateTV)
        val titleTV: TextView = v.findViewById(R.id.titleTV)
        val msgTV: TextView = v.findViewById(R.id.msgTV)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = data[position]
        holder.dateTV.text = try {
            DateTime(notification.createdDate).toString("dd/MM/YYYY HH:mm")
        } catch (e: Exception) {
            notification.createdDate
        }
        holder.titleTV.text = notification.title
        holder.msgTV.text = notification.msg
    }

    override fun getItemCount(): Int = data.size

    fun getItem(position: Int): Notification? {
        return data.getOrNull(position)
    }

    fun removeAt(position: Int): Notification? {
        if (position < 0 || position >= data.size) {
            return null
        }
        val removed = data.removeAt(position)
        notifyItemRemoved(position)
        return removed
    }

    fun clearAll() {
        val size = data.size
        if (size == 0) {
            return
        }
        data.clear()
        notifyItemRangeRemoved(0, size)
    }

    fun isEmpty(): Boolean = data.isEmpty()
}
