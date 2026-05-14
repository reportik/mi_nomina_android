package com.iteknia.minomina.notifications

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.Api
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.models.Notification
import com.iteknia.minomina.models.Payroll
import com.iteknia.minomina.utils.Utils
import java.util.*

class NotificationsActivity: BaseActivity() {

    override val tag: String
        get() = NotificationsActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_notifications
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        getToolbar()
        setupActionBar()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> onBackPressed()
        }
        return true
    }

    override fun onResume() {
        super.onResume()
        getNotifications()
    }

    private fun getNotifications() {
        isLoading()
        Api.getNotifications(this, object : Api.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())
                val gson = Gson()
                val notificationsList: List<Notification> = gson.fromJson(
                    response,
                    Array<Notification>::class.java
                ).toList()
                loadNotifications(notificationsList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
            }
        })
    }

    private fun loadNotifications(notifications: List<Notification>) {

        val notificationsRecycler = findViewById<RecyclerView>(R.id.notificationsRecycler)
        val notificationsEmptyView = findViewById<LinearLayout>(R.id.emptyView)

        if(notifications.isEmpty()) {
            notificationsRecycler?.visibility = View.GONE
            notificationsEmptyView?.visibility = View.VISIBLE

        } else {
            notificationsRecycler?.visibility = View.VISIBLE
            notificationsEmptyView?.visibility = View.GONE

            val payrollAdapter = NotificationsAdapter(notifications.reversed())
            notificationsRecycler?.adapter = payrollAdapter
            notificationsRecycler?.layoutManager = LinearLayoutManager(this)
        }

    }

    private fun setupActionBar() {
        Utils.log(tag, "setupActionBar")
        setSupportActionBar(toolbar)
        val actionBar = supportActionBar ?: return
        actionBar.setDisplayHomeAsUpEnabled(true)
        actionBar.setDisplayShowHomeEnabled(true)
        actionBar.elevation = 5f
        actionBar.setDisplayShowTitleEnabled(false)
        title?.text = getString(R.string.notifications_title)
    }

}