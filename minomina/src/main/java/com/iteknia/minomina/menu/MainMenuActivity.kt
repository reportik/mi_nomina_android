package com.iteknia.minomina.menu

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
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.custom.SpinnerAdapter
import com.iteknia.minomina.generatepassword.ChangePasswordActivity
import com.iteknia.minomina.leaveOfAbsence.LeaveOfAbsenceListActivity
import com.iteknia.minomina.login.LoginActivity
import com.iteknia.minomina.models.LeaveOfAbsence
import com.iteknia.minomina.models.LeaveOfAbsenceType
import com.iteknia.minomina.notifications.NotificationsActivity
import com.iteknia.minomina.payroll.PayrollActivity
import com.iteknia.minomina.payroll.PayrollDetailFragment
import com.iteknia.minomina.payroll.PayrollListFragment
import com.iteknia.minomina.utils.Utils
import org.joda.time.DateTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainMenuActivity: BaseActivity(){

    override val tag: String
        get() = MainMenuActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_main_menu
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, object: OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
            }
        })
        getToolbar()
        setupActionBar()

        val payrollBtn = findViewById<MaterialCardView>(R.id.payrollBtn)
        val leaveOfAbsenceBtn = findViewById<MaterialCardView>(R.id.leaveOfAbsenceBtn)


        payrollBtn.setOnClickListener {
            val loginIntent = Intent(this, LoginActivity::class.java)
            loginIntent.putExtra("loginType", "MiNomina")
            startActivity(loginIntent)
        }
        leaveOfAbsenceBtn.setOnClickListener {
            val loginIntent = Intent(this, LoginActivity::class.java)
            loginIntent.putExtra("loginType", "Invtek")
            startActivity(loginIntent)
        }


    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(false)
        actionBar.setDisplayShowHomeEnabled(false)
        actionBar.elevation = 5f
        actionBar.title = getString(R.string.app_name)

    }
}