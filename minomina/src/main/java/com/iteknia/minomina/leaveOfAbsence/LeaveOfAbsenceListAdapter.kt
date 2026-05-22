package com.iteknia.minomina.leaveOfAbsence

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.LeaveOfAbsence
import org.joda.time.format.DateTimeFormat

class LeaveOfAbsenceListAdapter(
    private val data: List<LeaveOfAbsence>,
    private val onLeaveOfAbsenceListInteraction: OnLeaveOfAbsenceListInteraction
) : RecyclerView.Adapter<LeaveOfAbsenceListAdapter.ViewHolder>() {

    private val formatter = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss")

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        var buttonsLayout: LinearLayout
        var cancelBtn: ImageView
        var archiveBtn: ImageView
        var folioTV: TextView
        var startDateTV: TextView
        var endDateTV: TextView
        var typeTV: TextView
        var reasonTV: TextView
        var statusTV: TextView
        var durationTV: TextView
        var notaRhTV: TextView
        var notaRhLayout: LinearLayout

        init {
            buttonsLayout = v.findViewById(R.id.buttonsLayout)
            cancelBtn = v.findViewById(R.id.deleteBtn)
            archiveBtn = v.findViewById(R.id.archiveBtn)
            folioTV = v.findViewById(R.id.folioTV)
            startDateTV = v.findViewById(R.id.startDateTV)
            endDateTV = v.findViewById(R.id.endDateTV)
            typeTV = v.findViewById(R.id.typeTV)
            reasonTV = v.findViewById(R.id.reasonTV)
            statusTV = v.findViewById(R.id.statusTV)
            durationTV = v.findViewById(R.id.durationTV)
            notaRhTV = v.findViewById(R.id.notaRhTV)
            notaRhLayout = v.findViewById(R.id.notaRhLayout)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val todoView = inflater.inflate(R.layout.row_leave_of_absence, parent, false)
        return ViewHolder(todoView)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val leaveOfAbsence = data[position]

        holder.folioTV.text = leaveOfAbsence.Folio
        holder.startDateTV.text = formatter.parseDateTime(leaveOfAbsence.FechaInicio).toString("dd/MM/yyyy HH:mm")
        holder.endDateTV.text = formatter.parseDateTime(leaveOfAbsence.FechaFin).toString("dd/MM/yyyy HH:mm")
        holder.typeTV.text = leaveOfAbsence.TipoPermiso
        holder.reasonTV.text = leaveOfAbsence.Motivo
        holder.statusTV.text = leaveOfAbsence.Estatus
        holder.durationTV.text = leaveOfAbsence.Duracion.toString()
        applyStatusStyle(holder.statusTV, leaveOfAbsence.Estatus)

        val mostrarNotaRh = (leaveOfAbsence.Estatus == "APROBADO" || leaveOfAbsence.Estatus == "RECHAZADO")
                && leaveOfAbsence.NotaRH.isNotBlank()
        if (mostrarNotaRh) {
            holder.notaRhLayout.visibility = View.VISIBLE
            holder.notaRhTV.text = leaveOfAbsence.NotaRH
        } else {
            holder.notaRhLayout.visibility = View.GONE
        }

        holder.cancelBtn.visibility = View.GONE
        holder.archiveBtn.visibility = View.GONE
        holder.buttonsLayout.visibility = View.GONE

        when (leaveOfAbsence.Estatus) {
            "ENVIADO" -> {
                holder.buttonsLayout.visibility = View.VISIBLE
                holder.cancelBtn.visibility = View.VISIBLE
            }
            "APROBADO", "RECHAZADO" -> {
                holder.buttonsLayout.visibility = View.VISIBLE
                holder.archiveBtn.visibility = View.VISIBLE
            }
        }

        holder.cancelBtn.setOnClickListener {
            onLeaveOfAbsenceListInteraction.onCancelLeaveOfAbsence(leaveOfAbsence)
        }
        holder.archiveBtn.setOnClickListener {
            onLeaveOfAbsenceListInteraction.onArchiveLeaveOfAbsence(leaveOfAbsence)
        }
    }

    private fun applyStatusStyle(statusTV: TextView, estatus: String) {
        val context = statusTV.context
        val backgroundColor = when (estatus) {
            "APROBADO" -> R.color.leave_status_approved
            "RECHAZADO" -> R.color.leave_status_rejected
            "EN REVISION" -> R.color.leave_status_review
            "ENVIADO" -> R.color.leave_status_sent
            else -> R.color.leave_status_default
        }
        val padding = (6 * context.resources.displayMetrics.density).toInt()
        statusTV.setBackgroundColor(ContextCompat.getColor(context, backgroundColor))
        statusTV.setTextColor(ContextCompat.getColor(context, android.R.color.white))
        statusTV.setTypeface(statusTV.typeface, Typeface.BOLD)
        statusTV.setPadding(padding, padding, padding, padding)
    }

    interface OnLeaveOfAbsenceListInteraction {
        fun onCancelLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence)
        fun onArchiveLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence)
    }
}
