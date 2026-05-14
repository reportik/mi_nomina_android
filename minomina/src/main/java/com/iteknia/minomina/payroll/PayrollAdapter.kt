package com.iteknia.minomina.payroll

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.Payroll
import org.joda.time.DateTime
import java.time.LocalDateTime

class PayrollAdapter(private val context: Context,
                     private val data: List<Payroll>,
                     private val onPayrollListInteraction: OnPayrollListInteraction)
    : RecyclerView.Adapter<PayrollAdapter.ViewHolder>() {

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var statusColorView: View = v.findViewById(R.id.statusColorView)
        var nameTV: TextView = v.findViewById(R.id.nameTV)
        var viewedDateTV: TextView = v.findViewById(R.id.viewedDateTV)
        var statusIcon: ImageView = v.findViewById(R.id.statusIcon)
        var statusDateTV: TextView = v.findViewById(R.id.statusDateTV)
        var downloadedDateTV: TextView = v.findViewById(R.id.downloadedDateTV)
        var folioTV: TextView = v.findViewById(R.id.folioTV)
        var commentsTV: TextView = v.findViewById(R.id.commentsTV)


    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val inflater = LayoutInflater.from(context)
        val todoView = inflater.inflate(R.layout.row_payroll, parent, false)
        return ViewHolder(todoView)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val payroll = data[position]

        val statusColorView = holder.statusColorView
        val nameTV = holder.nameTV
        val viewedDateTV = holder.viewedDateTV
        val statusIcon = holder.statusIcon
        val statusDateTV = holder.statusDateTV
        val downloadedDateTV = holder.downloadedDateTV
        val folioTV = holder.folioTV
        val commentsTV = holder.commentsTV


        if(payroll.status == Payroll.STATUS_REJECTED)
            statusColorView.setBackgroundResource(R.color.payroll_rejected_color)
        else
            statusColorView.setBackgroundResource(R.color.main_color)

        nameTV.text = payroll.name
        viewedDateTV.text = if(payroll.viewedDate != null) DateTime(payroll.viewedDate).toString("yyyy-MM-dd hh:mm aa")
                            else context.getString(R.string.payroll_empty_lbl)

        downloadedDateTV.text = if(payroll.downloadedDate != null) DateTime(payroll.downloadedDate).toString("yyyy-MM-dd hh:mm aa")
        else context.getString(R.string.payroll_empty_lbl)

        statusDateTV.text = if(payroll.acceptedOrRejectedDate != null) DateTime(payroll.acceptedOrRejectedDate).toString("yyyy-MM-dd hh:mm aa")
        else context.getString(R.string.payroll_empty_lbl)

        if(payroll.status == Payroll.STATUS_REJECTED) {
            folioTV.visibility = View.VISIBLE
            commentsTV.visibility = View.VISIBLE
            folioTV.text = context.getString(R.string.payroll_folio_lbl, payroll.folio)
            commentsTV.text = payroll.observation
            statusIcon.setImageResource(R.drawable.ic_rejected)
        }else {
            folioTV.visibility = View.GONE
            commentsTV.visibility = View.GONE
            statusIcon.setImageResource(R.drawable.ic_accepted)
            folioTV.text = ""
            commentsTV.text = ""
        }

        holder.itemView.setOnClickListener { onPayrollListInteraction.onItemSelected(payroll) }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    interface OnPayrollListInteraction {
        fun onItemSelected(payroll: Payroll)
    }
}