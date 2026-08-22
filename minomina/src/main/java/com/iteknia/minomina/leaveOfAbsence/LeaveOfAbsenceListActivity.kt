package com.iteknia.minomina.leaveOfAbsence

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.models.LeaveOfAbsence
import com.iteknia.minomina.models.VacationSummary
import com.iteknia.minomina.utils.Utils
import com.iteknia.minomina.utils.VacationFormatter
import com.iteknia.minomina.utils.VacationKardexBinder

class LeaveOfAbsenceListActivity : BaseActivity(),
    LeaveOfAbsenceListAdapter.OnLeaveOfAbsenceListInteraction {

    override val tag: String
        get() = LeaveOfAbsenceListActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_leave_of_absence_list
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private lateinit var leaveOfAbsenceListAdapter: LeaveOfAbsenceListAdapter
    private lateinit var leaveOfAbsenceList: RecyclerView
    private lateinit var emptyView: TextView
    private lateinit var summaryLayout: View
    private lateinit var vacationKardexLayout: View
    private lateinit var permisosMesTV: TextView
    private lateinit var vacacionesDisponiblesTV: TextView
    private var vacationSummary: VacationSummary? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getToolbar()
        setupActionBar()

        leaveOfAbsenceList = findViewById(R.id.leaveOfAbsenceList)
        emptyView = findViewById(R.id.emptyView)
        summaryLayout = findViewById(R.id.summaryLayout)
        vacationKardexLayout = findViewById(R.id.vacationKardexInclude)
        permisosMesTV = findViewById(R.id.permisosMesTV)
        vacacionesDisponiblesTV = findViewById(R.id.vacacionesDisponiblesTV)

        findViewById<FloatingActionButton>(R.id.addLeaveBtn).setOnClickListener {
            startActivity(Intent(this, NewLeaveActivity::class.java))
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_app_toolbar, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (handleToolbarLogoutItem(item) { onLogout() }) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        loadScreenData()
    }

    override fun onCancelLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence) {
        Utils.buildActionDialog(
            this,
            getString(R.string.cancel_leave_confirmation_msg),
            object : Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    processLeaveAction(leaveOfAbsence.Folio, "cancelar", R.string.cancel_success_msg)
                }
            })
    }

    override fun onArchiveLeaveOfAbsence(leaveOfAbsence: LeaveOfAbsence) {
        Utils.buildActionDialog(
            this,
            getString(R.string.archive_leave_confirmation_msg),
            object : Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    processLeaveAction(leaveOfAbsence.Folio, "archivar", R.string.archive_success_msg)
                }
            })
    }

    private fun loadScreenData() {
        getLeaveOfAbsenceSummary()
        getLeaveOfAbsenceData()
    }

    private fun updateLeaveOfAbsences(leaveOfAbsences: List<LeaveOfAbsence>) {
        if (leaveOfAbsences.isNotEmpty()) {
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

    private fun getLeaveOfAbsenceSummary() {
        ApiInvetek.getLeaveOfAbsencesSummary(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val summary = VacationKardexBinder.parseSummary(response) ?: return
                vacationSummary = summary
                summaryLayout.visibility = View.VISIBLE
                permisosMesTV.text = response?.asJsonObject?.get("permisosUltimoMes")?.asString ?: "0"
                vacacionesDisponiblesTV.text = VacationFormatter.format(summary.diasDisponibles, 1)
                VacationKardexBinder.bind(vacationKardexLayout, summary)
            }

            override fun onResponse() {}

            override fun onError(error: String?) {
                summaryLayout.visibility = View.GONE
            }
        })
    }

    private fun getLeaveOfAbsenceData() {
        isLoading()
        ApiInvetek.getLeaveOfAbsences(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val array = response?.asJsonObject?.get("data")?.asJsonArray
                val leaveOfAbsenceList = Gson().fromJson(array, Array<LeaveOfAbsence>::class.java).toList()
                updateLeaveOfAbsences(leaveOfAbsenceList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(
                    this@LeaveOfAbsenceListActivity,
                    error ?: getString(R.string.general_error_msg)
                )
            }
        })
    }

    private fun processLeaveAction(leaveOfAbsenceId: String, accion: String, successMessageRes: Int) {
        isLoading()
        ApiInvetek.deleteLeaveOfAbsences(
            this,
            leaveOfAbsenceId,
            accion,
            object : ApiInvetek.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    val result = ApiInvetek.parseApiResponse(response)
                    val message = result.mensaje ?: getString(successMessageRes)
                    Utils.buildOkDialog(this@LeaveOfAbsenceListActivity, message)
                    loadScreenData()
                }

                override fun onResponse() {
                    isDone()
                }

                override fun onError(error: String?) {
                    Utils.buildOkDialog(
                        this@LeaveOfAbsenceListActivity,
                        error ?: getString(R.string.general_error_msg)
                    )
                }
            })
    }

    private fun onLogout() {
        confirmLogout()
    }

    private fun setupActionBar() {
        enableToolbarBackNavigation(getString(R.string.main_menu_leave_of_absence))
        title?.text = getString(R.string.main_menu_leave_of_absence)
    }

    override fun onSupportNavigateUp(): Boolean {
        navigateUpOrFinish()
        return true
    }
}
