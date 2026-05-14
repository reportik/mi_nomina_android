package com.iteknia.minomina.leaveOfAbsence

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.custom.SpinnerAdapter
import com.iteknia.minomina.models.LeaveOfAbsence
import com.iteknia.minomina.models.LeaveOfAbsenceType
import com.iteknia.minomina.payroll.PayrollDetailFragment
import com.iteknia.minomina.payroll.PayrollListFragment
import com.iteknia.minomina.utils.Utils
import org.joda.time.DateTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LeaveOfAbsenceListActivity: BaseActivity(),
    LeaveOfAbsenceListAdapter.OnLeaveOfAbsenceListInteraction{

    override val tag: String
        get() = LeaveOfAbsenceListActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_leave_of_absence_list
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private lateinit var leaveOfAbsenceListAdapter: LeaveOfAbsenceListAdapter
    private lateinit var leaveOfAbsenceList: RecyclerView
    private lateinit var emptyView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object: OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
            }
        })
        getToolbar()
        setupActionBar()

        leaveOfAbsenceList = findViewById(R.id.leaveOfAbsenceList)
        emptyView = findViewById(R.id.emptyView)
        val newLeaveBtn = findViewById<FloatingActionButton>(R.id.addLeaveBtn)
        newLeaveBtn.setOnClickListener { onNewLeaveOfAbsence() }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {

        menuInflater.inflate(R.menu.menu_leave, menu)

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.actionLogout -> onLogout()
        }
        return true
    }

    override fun onResume() {
        super.onResume()
        onLeaveOfAbsenceListFragmentReady()
    }

    private fun onLeaveOfAbsenceListFragmentReady() {
        getLeaveOfAbsenceData()
    }

    override fun onEditLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence) {
        _onEditLeaveOfAbsence(leaveOfAbsence)
    }

    override fun onDeleteLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence, isArchive: Boolean) {
        _onDeleteLeaveOfAbsence(leaveOfAbsence, isArchive)
    }

    private fun _onEditLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence) {
        val editLeaveOfAbsenceIntent = Intent(this, EditLeaveActivity::class.java)
        editLeaveOfAbsenceIntent.putExtra("leaveOfAbsenceId", leaveOfAbsence.Id)
        editLeaveOfAbsenceIntent.putExtra("startDate" , leaveOfAbsence.CHI_FechaInicio)
        editLeaveOfAbsenceIntent.putExtra("endDate" , leaveOfAbsence.CHI_FechaTermino)
        editLeaveOfAbsenceIntent.putExtra("leaveType" , leaveOfAbsence.PermisoId)
        editLeaveOfAbsenceIntent.putExtra("leaveTypeString" , leaveOfAbsence.PermisoDescripcion)
        editLeaveOfAbsenceIntent.putExtra("reasons" , leaveOfAbsence.Descripcion)
        startActivity(editLeaveOfAbsenceIntent)
    }

    private fun _onDeleteLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence, isArchive: Boolean) {
        Utils.buildActionDialog(this, getString(if(isArchive)R.string.archive_leave_confirmation_msg
        else R.string.delete_leave_confirmation_msg),
            object: Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    deleteLeaveOfAbsence(leaveOfAbsence.Id, isArchive)
                }
            })
    }

    private fun onNewLeaveOfAbsence() {
        startActivity(Intent(this, NewLeaveActivity::class.java))
    }
    private fun updateLeaveOfAbsences(leaveOfAbsences: List<LeaveOfAbsence>) {

        if(leaveOfAbsences.isNotEmpty()) {
            emptyView.visibility = View.GONE
            leaveOfAbsenceList.visibility = View.VISIBLE
            leaveOfAbsenceListAdapter = LeaveOfAbsenceListAdapter(leaveOfAbsences, this)
            leaveOfAbsenceList.adapter = leaveOfAbsenceListAdapter
            leaveOfAbsenceList.layoutManager = LinearLayoutManager(this)


        } else {
            emptyView.visibility = View.VISIBLE
            leaveOfAbsenceList.visibility = View.GONE
        }

    }

    private fun getLeaveOfAbsenceData() {
        isLoading()
        ApiInvetek.getLeaveOfAbsences(this, object: ApiInvetek.RequestListener<JsonElement?>{
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())

                val leaveOfAbsenceList = Gson().fromJson(
                    response?.asJsonObject?.get("permisosUsuario")?.asJsonArray,
                    Array<LeaveOfAbsence>::class.java
                ).toList()

                updateLeaveOfAbsences(leaveOfAbsenceList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(this@LeaveOfAbsenceListActivity, getString(R.string.general_error_msg))
            }
        })
    }

    private fun deleteLeaveOfAbsence(leaveOfAbsenceId: String, isArchive: Boolean) {
        isLoading()
        ApiInvetek.deleteLeaveOfAbsences(this, leaveOfAbsenceId, object: ApiInvetek.RequestListener<JsonElement?>{
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())
                if(isArchive)
                    Utils.buildOkDialog(this@LeaveOfAbsenceListActivity, getString(R.string.archive_success_msg))
                else
                    Utils.buildOkDialog(this@LeaveOfAbsenceListActivity, getString(R.string.delete_success_msg))

                getLeaveOfAbsenceData()

            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(this@LeaveOfAbsenceListActivity, getString(R.string.general_error_msg))
            }
        })
    }

    private fun onLogout() {
        Utils.buildActionDialog(this, getString(R.string.logout_confirmation_msg),
            object: Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    Utils.logout(this@LeaveOfAbsenceListActivity)
                }
            })
    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(false)
        actionBar.setDisplayShowHomeEnabled(false)
        actionBar.elevation = 5f
        actionBar.setDisplayShowTitleEnabled(false)
        title?.text = getString(R.string.leave_of_absence_title)

    }
}