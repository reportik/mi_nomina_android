package com.iteknia.minomina.leaveOfAbsence

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.MenuItem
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
import org.joda.time.format.DateTimeFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditLeaveActivity: BaseActivity() {

    override val tag: String
        get() = EditLeaveActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_edit_leave
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private var startDateCalendar = Calendar.getInstance()
    private var endDateCalendar = Calendar.getInstance()

    private val leaveOfAbsenceId: String by lazy { intent.extras?.getString("leaveOfAbsenceId", null) !!}
    private val startDate: String by lazy { intent.extras?.getString("startDate", null) !!}
    private val endDate: String by lazy { intent.extras?.getString("endDate", null) !!}
    private val leaveType: String by lazy { intent.extras?.getString("leaveType", null) !!}
    private val leaveTypeString: String by lazy { intent.extras?.getString("leaveTypeString", null) !!}
    private val reasons: String by lazy { intent.extras?.getString("reasons", null) !!}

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

        val formatter = DateTimeFormat.forPattern("YYYY-MM-dd HH:mm:ss")
        val startDate = formatter.parseDateTime(startDate)
        val endDate = formatter.parseDateTime(endDate)
        startDateCalendar.timeInMillis = startDate.millis
        endDateCalendar.timeInMillis = endDate.millis
        startDateET.setText(startDate.toString("dd/MM/yyyy"))
        startHourET.setText(startDate.toString("HH:mm"))
        endDateET.setText(endDate.toString("dd/MM/yyyy"))
        endHourET.setText(endDate.toString("HH:mm"))

        commentsET.setText(reasons)
        startDateET.setOnClickListener { displayDatePicker(startDateCalendar, true) }
        startHourET.setOnClickListener { displayTimePicker(startDateCalendar, true) }

        endDateET.setOnClickListener { displayDatePicker(endDateCalendar, false) }
        endHourET.setOnClickListener { displayTimePicker(endDateCalendar, false) }

        saveBtn.setOnClickListener { onSaveLeave() }
        getLeaveOfAbsenceTypes()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
        }
        return true
    }

    private fun displayDatePicker(calendar: Calendar, isStartDate: Boolean) {
        val dateDialog = DatePickerDialog(this,R.style.DateTimePicker,
            { p0, year, monthOfYear, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, monthOfYear)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                val myFormat = "dd/MM/yyyy"
                val sdf = SimpleDateFormat(myFormat, Locale.US)
                if(isStartDate) {
                    startDateET.setText(sdf.format(calendar.time))
                }
                else
                    endDateET.setText(sdf.format(calendar.time))
                validateTime(calendar, isStartDate)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH))

        if(isStartDate) {
            dateDialog.datePicker.minDate = DateTime().millis
        } else
            dateDialog.datePicker.minDate = DateTime(startDateCalendar.timeInMillis).minusDays(1).millis
        dateDialog.show()
    }

    private fun displayTimePicker(calendar: Calendar, isStartDate: Boolean) {

        val timePicker = TimePickerDialog(
            // pass the Context
            this,
            R.style.DateTimePicker,
            { p0, hourOfDay, minute ->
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

        if(isStartDate) {

            val auxCalendar = Calendar.getInstance()
            if(calendar.after(auxCalendar)) {
                startHourET.setText("${calendar.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(calendar.get(Calendar.MINUTE))}")
                endDateET.setText("")
                endHourET.setText("")
                endDateCalendar.timeInMillis = startDateCalendar.timeInMillis
                endDateCalendar.add(Calendar.DAY_OF_MONTH, 1)
                endDateCalendar.add(Calendar.HOUR,1)
            } else {
                calendar.set(Calendar.HOUR_OF_DAY, auxCalendar.get(Calendar.HOUR_OF_DAY))
                calendar.set(Calendar.MINUTE, auxCalendar.get(Calendar.MINUTE))
                startHourET.setText("${auxCalendar.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(calendar.get(Calendar.MINUTE))}")
                Utils.buildOkDialog(this, getString(R.string.date_error))
            }
        } else {
            if(startDateET.text?.isNotEmpty()!! && startHourET.text?.isNotEmpty()!!) {
                if(calendar.after(startDateCalendar)) {
                    endHourET.setText("${calendar.get(Calendar.HOUR_OF_DAY)}:${"%02d".format(calendar.get(Calendar.MINUTE))}")

                } else {
                    endDateET.setText("")
                    endHourET.setText("")
                    endDateCalendar.timeInMillis = startDateCalendar.timeInMillis
                    endDateCalendar.add(Calendar.DAY_OF_MONTH, 1)
                    endDateCalendar.add(Calendar.HOUR,1)
                    Utils.buildOkDialog(this, getString(R.string.end_date_invalid_error))
                }
            } else {
                Utils.buildOkDialog(this, getString(R.string.start_date_not_selected_error))
            }
        }

    }
    private fun loadLeaveTypes(leaveOfAbsenceTypesList: List<LeaveOfAbsenceType>) {
        val permissionTypesListStrings = ArrayList<String>()
        leaveOfAbsenceTypesList.forEach {
            permissionTypesListStrings.add(it.permiso)
        }

        val leavesAdapter = SpinnerAdapter(
            this, R.layout.simple_spinner_item_custom
        )
        leavesAdapter.add(getString(R.string.select_leave_type_hint))
        leavesAdapter.addAll(permissionTypesListStrings)
        leavesAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item_custom)

        leaveTypesSP.adapter = leavesAdapter
        leaveTypesSP.setSelection(permissionTypesListStrings.indexOf(leaveTypeString)+1, true)
    }

    private fun getLeaveOfAbsenceTypes() {
        isLoading()
        ApiInvetek.getLeaveOfAbsencesTypes(this, object: ApiInvetek.RequestListener<JsonElement?>{
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())

                leaveOfAbsenceList = Gson().fromJson(
                    response?.asJsonObject?.get("permisos")?.asJsonArray,
                    Array<LeaveOfAbsenceType>::class.java
                ).toList()

                loadLeaveTypes(leaveOfAbsenceList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
            }
        })
    }

    private fun checkData(): Boolean {

        if(startDateET.text?.isEmpty()!!) {
            Utils.buildOkDialog(this, getString(R.string.start_date_blank_error))
        } else if(startHourET.text?.isEmpty()!!) {
            Utils.buildOkDialog(this, getString(R.string.start_hour_blank_error))
            return false
        } else if(endDateET.text?.isEmpty()!!) {
            Utils.buildOkDialog(this, getString(R.string.end_date_blank_error))
            return false
        } else if(endHourET.text?.isEmpty()!!) {
            Utils.buildOkDialog(this, getString(R.string.end_hour_blank_error))
            return false
        } else if(leaveTypesSP.selectedItemPosition <= 0) {
            Utils.buildOkDialog(this, getString(R.string.leave_type_blank_error))
            return false
        } else if(commentsET.text.isEmpty()) {
            Utils.buildOkDialog(this, getString(R.string.reason_blank_error))
            return false
        }
        return true
    }

    private fun onSaveLeave() {
        if(checkData()) {
            isLoading()
            val leaveOfAbsenceRequest = ApiInvetek.LeaveOfAbsenceRequest(
                leaveOfAbsenceList[leaveTypesSP.selectedItemPosition -1].permisoId,
                DateTime(startDateCalendar.timeInMillis).toString("dd/MM/yyyy HH:mm:ss"),
                DateTime(endDateCalendar.timeInMillis).toString("dd/MM/yyyy HH:mm:ss"),
                commentsET.text.toString()
            )
            ApiInvetek.updateLeaveOfAbsences(this,leaveOfAbsenceId,
                leaveOfAbsenceRequest,
                object: ApiInvetek.RequestListener<JsonElement?>{
                override fun onSuccess(response: JsonElement?) {
                    Utils.log(tag, response.toString())
                    Utils.buildNoCancelableDialog(this@EditLeaveActivity,
                        getString(R.string.leave_updated_success),
                        object : Utils.OnDialogActionInteraction{
                            override fun onDialogAction() {
                                finish()
                            }
                        })
                }

                override fun onResponse() {
                    isDone()
                }

                override fun onError(error: String?) {
                    Utils.buildOkDialog(this@EditLeaveActivity, getString(R.string.leave_updated_error))
                }
            })
        }
    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowHomeEnabled(true)
        actionBar.elevation = 5f
        actionBar.title = getString(R.string.edit_leave_title)

    }
}