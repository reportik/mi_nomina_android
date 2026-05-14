package com.iteknia.minomina.leaveOfAbsence

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.iteknia.minomina.R
import com.iteknia.minomina.models.LeaveOfAbsence
import org.joda.time.format.DateTimeFormat

class LeaveOfAbsenceListAdapter(private val data: List<LeaveOfAbsence>,
                                private val onLeaveOfAbsenceListInteraction: OnLeaveOfAbsenceListInteraction)
    : RecyclerView.Adapter<LeaveOfAbsenceListAdapter.ViewHolder>(){

    val formatter = DateTimeFormat.forPattern("YYYY-MM-dd HH:mm:ss")
    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {

        var buttonsLayout: LinearLayout
        var editBtn: ImageView
        var deleteBtn: ImageView
        var archiveBtn: ImageView
        var folioTV: TextView
        var startDateTV: TextView
        var endDateTV: TextView
        var typeTV: TextView
        var reasonTV: TextView
        var statusTV: TextView


        init {
            buttonsLayout = v.findViewById(R.id.buttonsLayout)
            editBtn = v.findViewById(R.id.editBtn)
            deleteBtn = v.findViewById(R.id.deleteBtn)
            archiveBtn = v.findViewById(R.id.archiveBtn)
            folioTV = v.findViewById(R.id.folioTV)
            startDateTV = v.findViewById(R.id.startDateTV)
            endDateTV = v.findViewById(R.id.endDateTV)
            typeTV = v.findViewById(R.id.typeTV)
            reasonTV = v.findViewById(R.id.reasonTV)
            statusTV = v.findViewById(R.id.statusTV)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val context = parent.context
        val inflater = LayoutInflater.from(context)
        val todoView = inflater.inflate(R.layout.row_leave_of_absence, parent, false)
        return ViewHolder(todoView)
    }

    override fun getItemCount(): Int {
        return  data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val leaveOfAbsence = data[position]


        val buttonsLayout = holder.buttonsLayout
        val editBtn = holder.editBtn
        val deleteBtn = holder.deleteBtn
        val archiveBtn = holder.archiveBtn
        val startDateTV = holder.startDateTV
        val folioTV = holder.folioTV
        val endDateTV = holder.endDateTV
        val typeTV = holder.typeTV
        val reasonTV = holder.reasonTV
        val statusTV = holder.statusTV

        folioTV.text = leaveOfAbsence.Id
        startDateTV.text = formatter.parseDateTime(leaveOfAbsence.CHI_FechaInicio).toString("dd/MM/yyyy HH:mm")
        endDateTV.text = formatter.parseDateTime(leaveOfAbsence.CHI_FechaTermino).toString("dd/MM/yyyy HH:mm")
        typeTV.text = leaveOfAbsence.PermisoDescripcion
        reasonTV.text = leaveOfAbsence.Descripcion
        statusTV.text = leaveOfAbsence.Estatus

        when (leaveOfAbsence.Estatus) {
            "RECHAZADO", "APROBADO" -> {
                buttonsLayout.visibility = View.VISIBLE
                editBtn.visibility = View.GONE
                deleteBtn.visibility = View.GONE
                archiveBtn.visibility = View.VISIBLE
            }
            "EN REVISION" -> {
                buttonsLayout.visibility = View.GONE
                editBtn.visibility = View.GONE
                deleteBtn.visibility = View.GONE
                archiveBtn.visibility = View.GONE
            }
            "ENVIADO" -> {
                buttonsLayout.visibility = View.VISIBLE
                editBtn.visibility = View.VISIBLE
                deleteBtn.visibility = View.VISIBLE
                archiveBtn.visibility = View.GONE
            }
        }
        editBtn.setOnClickListener { onLeaveOfAbsenceListInteraction.onEditLeaveOfAbsence(leaveOfAbsence) }
        deleteBtn.setOnClickListener {
            onLeaveOfAbsenceListInteraction.onDeleteLeaveOfAbsence(leaveOfAbsence,
                (leaveOfAbsence.Estatus == "RECHAZADO" || leaveOfAbsence.Estatus == "APROBADO" ))
        }
        archiveBtn.setOnClickListener {
            onLeaveOfAbsenceListInteraction.onDeleteLeaveOfAbsence(leaveOfAbsence,
                (leaveOfAbsence.Estatus == "RECHAZADO" || leaveOfAbsence.Estatus == "APROBADO" ))
        }

    }

    interface OnLeaveOfAbsenceListInteraction {
        fun onEditLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence)
        fun onDeleteLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence, isArchive: Boolean)
    }
}