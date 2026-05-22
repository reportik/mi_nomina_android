package com.iteknia.minomina.leaveOfAbsence

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.MenuItem
import android.widget.AdapterView
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.FragmentManager
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.custom.SpinnerAdapter
import com.iteknia.minomina.models.LeaveOfAbsenceType
import com.iteknia.minomina.utils.Utils
import org.joda.time.DateTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NewLeaveActivity : BaseActivity() {

    companion object {
        private const val CHE_VACACIONES = "6"
    }

    override val tag: String
        get() = NewLeaveActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_new_leave
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private var startDateCalendar = Calendar.getInstance()
    private var endDateCalendar = Calendar.getInstance()
    private var diasVacacionesDisponibles = 0f

    private lateinit var leaveOfAbsenceList: List<LeaveOfAbsenceType>

    private lateinit var startDateET: TextInputEditText
    private lateinit var startHourET: TextInputEditText
    private lateinit var endDateET: TextInputEditText
    private lateinit var endHourET: TextInputEditText
    private lateinit var leaveTypesSP: Spinner
    private lateinit var commentsET: EditText
    private lateinit var saveBtn: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getToolbar()
        setupActionBar()

        startDateET = findViewById(R.id.startDateET)
        startHourET = findViewById(R.id.startHourET)
        endDateET = findViewById(R.id.endDateET)
        endHourET = findViewById(R.id.endHourET)
        leaveTypesSP = findViewById(R.id.leaveTypesSP)
        commentsET = findViewById(R.id.commentsET)
        saveBtn = findViewById(R.id.saveBtn)

        applyDefaultDates()

        startDateET.setOnClickListener { displayDatePicker(startDateCalendar, true) }
        startHourET.setOnClickListener { displayTimePicker(startDateCalendar, true) }
        endDateET.setOnClickListener { displayDatePicker(endDateCalendar, false) }
        endHourET.setOnClickListener { displayTimePicker(endDateCalendar, false) }

        leaveTypesSP.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (position > 0 && leaveOfAbsenceList[position - 1].permisoId == CHE_VACACIONES) {
                    loadVacacionesDisponibles()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        saveBtn.setOnClickListener { onSaveLeave() }
        getLeaveOfAbsenceTypes()
        loadVacacionesDisponibles()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
        }
        return true
    }

    private fun applyDefaultDates() {
        val todayStart = DateTime().withTime(8, 0, 0, 0)
        val todayEnd = DateTime().withTime(18, 0, 0, 0)

        startDateCalendar.timeInMillis = todayStart.millis
        endDateCalendar.timeInMillis = todayEnd.millis

        startDateET.setText(todayStart.toString("dd/MM/yyyy"))
        startHourET.setText(todayStart.toString("HH:mm"))
        endDateET.setText(todayEnd.toString("dd/MM/yyyy"))
        endHourET.setText(todayEnd.toString("HH:mm"))
    }

    private fun todayStartMillis(): Long {
        return DateTime().withTimeAtStartOfDay().millis
    }

    private fun displayDatePicker(calendar: Calendar, isStartDate: Boolean) {
        val dateDialog = DatePickerDialog(
            this, R.style.DateTimePicker,
            { _, year, monthOfYear, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, monthOfYear)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
                if (isStartDate) {
                    startDateET.setText(sdf.format(calendar.time))
                } else {
                    endDateET.setText(sdf.format(calendar.time))
                }
                validateTime(calendar, isStartDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dateDialog.datePicker.minDate = if (isStartDate) {
            todayStartMillis()
        } else {
            DateTime(startDateCalendar.timeInMillis).withTimeAtStartOfDay().millis
        }
        dateDialog.show()
    }

    private fun displayTimePicker(calendar: Calendar, isStartDate: Boolean) {
        val timePicker = TimePickerDialog(
            this,
            R.style.DateTimePicker,
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                validateTime(calendar, isStartDate)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
        timePicker.show()
    }

    private fun validateTime(calendar: Calendar, isStartDate: Boolean) {
        if (isStartDate) {
            val today = DateTime().withTimeAtStartOfDay()
            val selected = DateTime(calendar.timeInMillis).withTimeAtStartOfDay()
            if (selected.isBefore(today)) {
                Utils.buildOkDialog(this, getString(R.string.start_date_today_error))
                applyDefaultDates()
                return
            }
            startHourET.setText(
                "${calendar.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(calendar.get(Calendar.MINUTE))}"
            )
            if (endDateET.text.isNullOrEmpty() || endHourET.text.isNullOrEmpty()) {
                endDateCalendar.timeInMillis = calendar.timeInMillis
                endDateCalendar.set(Calendar.HOUR_OF_DAY, 18)
                endDateCalendar.set(Calendar.MINUTE, 0)
                endDateET.setText(DateTime(endDateCalendar.timeInMillis).toString("dd/MM/yyyy"))
                endHourET.setText("18:00")
            }
        } else {
            if (startDateET.text.isNullOrEmpty() || startHourET.text.isNullOrEmpty()) {
                Utils.buildOkDialog(this, getString(R.string.start_date_not_selected_error))
                return
            }
            if (calendar.after(startDateCalendar) || calendar.timeInMillis == startDateCalendar.timeInMillis) {
                endHourET.setText(
                    "${calendar.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(calendar.get(Calendar.MINUTE))}"
                )
            } else {
                Utils.buildOkDialog(this, getString(R.string.end_date_invalid_error))
            }
        }
    }

    private fun loadLeaveTypes(leaveOfAbsenceTypesList: List<LeaveOfAbsenceType>) {
        val permissionTypesListStrings = ArrayList<String>()
        leaveOfAbsenceTypesList.forEach { permissionTypesListStrings.add(it.permiso) }

        val leavesAdapter = SpinnerAdapter(this, R.layout.simple_spinner_item_custom)
        leavesAdapter.add(getString(R.string.select_leave_type_hint))
        leavesAdapter.addAll(permissionTypesListStrings)
        leavesAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item_custom)
        leaveTypesSP.adapter = leavesAdapter
    }

    private fun parseTypesArray(response: JsonElement?): com.google.gson.JsonArray? {
        val obj = response?.asJsonObject ?: return null
        return obj.get("data")?.asJsonArray ?: obj.get("permisos")?.asJsonArray
    }

    private fun getLeaveOfAbsenceTypes() {
        isLoading()
        ApiInvetek.getLeaveOfAbsencesTypes(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                leaveOfAbsenceList = Gson().fromJson(
                    parseTypesArray(response),
                    Array<LeaveOfAbsenceType>::class.java
                ).toList()
                loadLeaveTypes(leaveOfAbsenceList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(this@NewLeaveActivity, error ?: getString(R.string.general_error_msg))
            }
        })
    }

    private fun loadVacacionesDisponibles() {
        ApiInvetek.getVacacionesDisponibles(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                diasVacacionesDisponibles = response?.asJsonObject?.get("diasDisponibles")?.asFloat ?: 0f
            }

            override fun onResponse() {}

            override fun onError(error: String?) {}
        })
    }

    private fun checkData(): Boolean {
        when {
            startDateET.text.isNullOrEmpty() -> Utils.buildOkDialog(this, getString(R.string.start_date_blank_error))
            startHourET.text.isNullOrEmpty() -> Utils.buildOkDialog(this, getString(R.string.start_hour_blank_error))
            endDateET.text.isNullOrEmpty() -> Utils.buildOkDialog(this, getString(R.string.end_date_blank_error))
            endHourET.text.isNullOrEmpty() -> Utils.buildOkDialog(this, getString(R.string.end_hour_blank_error))
            leaveTypesSP.selectedItemPosition <= 0 -> Utils.buildOkDialog(this, getString(R.string.leave_type_blank_error))
            commentsET.text.isEmpty() -> Utils.buildOkDialog(this, getString(R.string.reason_blank_error))
            else -> return true
        }
        return false
    }

    private fun formatApiDateTime(calendar: Calendar): String {
        return DateTime(calendar.timeInMillis).toString("dd-MM-yyyy HH:mm")
    }

    private fun onSaveLeave() {
        if (!checkData()) return

        val selectedType = leaveOfAbsenceList[leaveTypesSP.selectedItemPosition - 1]
        if (selectedType.permisoId == CHE_VACACIONES && diasVacacionesDisponibles <= 0f) {
            Utils.buildOkDialog(this, getString(R.string.vacation_days_unavailable_error))
            return
        }

        isLoading()
        val leaveOfAbsenceRequest = ApiInvetek.LeaveOfAbsenceRequest(
            selectedType.permisoId,
            formatApiDateTime(startDateCalendar),
            formatApiDateTime(endDateCalendar),
            commentsET.text.toString()
        )

        ApiInvetek.saveLeaveOfAbsences(this, leaveOfAbsenceRequest,
            object : ApiInvetek.RequestListener<JsonElement?> {
                override fun onSuccess(response: JsonElement?) {
                    val result = ApiInvetek.parseApiResponse(response)
                    val message = result.mensaje ?: getString(R.string.leave_saved_success)
                    Utils.buildNoCancelableDialog(
                        this@NewLeaveActivity,
                        message,
                        object : Utils.OnDialogActionInteraction {
                            override fun onDialogAction() {
                                finish()
                            }
                        })
                }

                override fun onResponse() {
                    isDone()
                }

                override fun onError(error: String?) {
                    Utils.buildOkDialog(
                        this@NewLeaveActivity,
                        error ?: getString(R.string.leave_saved_error)
                    )
                }
            })
    }

    private fun setupActionBar() {
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowHomeEnabled(true)
        actionBar.elevation = 5f
        actionBar.title = getString(R.string.new_leave_title)
    }
}
