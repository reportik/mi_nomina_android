package com.iteknia.minomina.menu

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentManager
import com.google.android.material.card.MaterialCardView
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.leaveOfAbsence.LeaveOfAbsenceListActivity
import com.iteknia.minomina.login.LoginActivity
import com.iteknia.minomina.notifications.NotificationsActivity
import com.iteknia.minomina.payroll.PayrollActivity
import com.iteknia.minomina.profile.ProfileActivity
import com.iteknia.minomina.utils.Utils

class MainMenuActivity : BaseActivity() {

    override val tag: String
        get() = MainMenuActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_main_menu
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private lateinit var employeeNameTV: TextView
    private var notificationsBadgeTV: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!Utils.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Menú principal: no volver al login con atrás.
            }
        })

        getToolbar()
        setupActionBar()

        employeeNameTV = findViewById(R.id.employeeNameTV)
        bindEmployeeName()

        findViewById<MaterialCardView>(R.id.payrollBtn).setOnClickListener {
            startActivity(Intent(this, PayrollActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.leaveOfAbsenceBtn).setOnClickListener {
            startActivity(Intent(this, LeaveOfAbsenceListActivity::class.java))
        }

        findViewById<MaterialCardView>(R.id.logoutBtn).setOnClickListener {
            onLogout()
        }

        findViewById<MaterialCardView>(R.id.MyprofileBtn).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (Utils.isLoggedIn()) {
            bindEmployeeName()
            refreshUnreadBadge()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main_toolbar, menu)
        val notificationsItem = menu?.findItem(R.id.actionNotifications)
        val actionView = notificationsItem?.actionView
        notificationsBadgeTV = actionView?.findViewById(R.id.notificationsBadge)
        actionView?.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
        refreshUnreadBadge()
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.actionNotifications -> {
                startActivity(Intent(this, NotificationsActivity::class.java))
                return true
            }
        }
        if (handleToolbarLogoutItem(item) { onLogout() }) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun refreshUnreadBadge() {
        if (!Utils.isLoggedIn()) {
            return
        }
        ApiInvetek.getUnreadNotificationsCount(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val count = response?.asJsonObject?.get("unreadCount")?.asInt ?: 0
                updateBadge(count)
            }

            override fun onResponse() {}

            override fun onError(error: String?) {}
        })
    }

    private fun updateBadge(count: Int) {
        val badge = notificationsBadgeTV ?: return
        if (count > 0) {
            badge.visibility = View.VISIBLE
            badge.text = if (count > 99) "99+" else count.toString()
        } else {
            badge.visibility = View.GONE
        }
    }

    private fun bindEmployeeName() {
        val saved = Utils.getEmployeeDisplayName()
        if (saved.isNotBlank()) {
            employeeNameTV.text = saved
            employeeNameTV.visibility = View.VISIBLE
            return
        }
        refreshEmployeeNameFromApi()
    }

    private fun refreshEmployeeNameFromApi() {
        ApiInvetek.me(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                val name = response?.asJsonObject?.get("EMP_Nombre")?.asString
                if (!name.isNullOrBlank()) {
                    Utils.saveEmployeeDisplayName(name)
                    employeeNameTV.text = name
                    employeeNameTV.visibility = View.VISIBLE
                }
            }

            override fun onResponse() {}

            override fun onError(error: String?) {}
        })
    }

    private fun onLogout() {
        confirmLogout()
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
