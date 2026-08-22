package com.iteknia.minomina.notifications

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.iteknia.minomina.R
import com.iteknia.minomina.api.ApiInvetek
import com.iteknia.minomina.custom.BaseActivity
import com.iteknia.minomina.models.Notification
import com.iteknia.minomina.utils.Utils
import kotlin.math.abs
import kotlin.math.min

class NotificationsActivity : BaseActivity() {

    override val tag: String
        get() = NotificationsActivity::class.java.name
    override val layoutId: Int
        get() = R.layout.activity_notifications
    override val mySupportFragmentManager: FragmentManager
        get() = supportFragmentManager

    private lateinit var notificationsRecycler: RecyclerView
    private lateinit var emptyView: LinearLayout
    private lateinit var clearAllBtn: MaterialButton
    private var adapter: NotificationsAdapter? = null
    private var swipeHelper: ItemTouchHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getToolbar()
        setupActionBar()

        notificationsRecycler = findViewById(R.id.notificationsRecycler)
        emptyView = findViewById(R.id.emptyView)
        clearAllBtn = findViewById(R.id.clearAllBtn)

        notificationsRecycler.layoutManager = LinearLayoutManager(this)
        attachSwipeToDelete()

        clearAllBtn.setOnClickListener {
            confirmClearAll()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> navigateUpOrFinish()
        }
        return true
    }

    override fun onResume() {
        super.onResume()
        getNotifications()
    }

    private fun getNotifications() {
        isLoading()
        ApiInvetek.getNotifications(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                Utils.log(tag, response.toString())
                val dataElement = response?.asJsonObject?.get("data")
                val notificationsList: List<Notification> =
                    if (dataElement != null && dataElement.isJsonArray) {
                        Gson().fromJson(dataElement, Array<Notification>::class.java).toList()
                    } else {
                        emptyList()
                    }
                loadNotifications(notificationsList)
                markAllAsReadIfNeeded(notificationsList)
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                if (!error.isNullOrBlank()) {
                    Utils.buildOkDialog(this@NotificationsActivity, error)
                }
            }
        })
    }

    private fun markAllAsReadIfNeeded(notifications: List<Notification>) {
        val hasUnread = notifications.any { !it.isRead }
        if (!hasUnread) {
            return
        }
        ApiInvetek.markAllNotificationsAsRead(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {}

            override fun onResponse() {}

            override fun onError(error: String?) {}
        })
    }

    private fun loadNotifications(notifications: List<Notification>) {
        val mutable = notifications.toMutableList()
        adapter = NotificationsAdapter(mutable)
        notificationsRecycler.adapter = adapter
        updateEmptyState()
    }

    private fun updateEmptyState() {
        val empty = adapter == null || adapter!!.isEmpty()
        notificationsRecycler.visibility = if (empty) View.GONE else View.VISIBLE
        emptyView.visibility = if (empty) View.VISIBLE else View.GONE
        clearAllBtn.isEnabled = !empty
        clearAllBtn.alpha = if (empty) 0.45f else 1f
    }

    private fun attachSwipeToDelete() {
        val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ContextCompat.getColor(this@NotificationsActivity, R.color.leave_status_rejected)
        }
        val deleteIcon: Drawable? =
            ContextCompat.getDrawable(this, R.drawable.ic_delete_white)
        val iconMargin = (16 * resources.displayMetrics.density).toInt()

        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position == RecyclerView.NO_POSITION) {
                    return
                }
                deleteNotificationAt(position)
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX < 0) {
                    val itemView = viewHolder.itemView
                    val background = RectF(
                        itemView.right + dX,
                        itemView.top.toFloat(),
                        itemView.right.toFloat(),
                        itemView.bottom.toFloat()
                    )
                    c.drawRect(background, backgroundPaint)

                    deleteIcon?.let { icon ->
                        val iconSize = icon.intrinsicHeight
                        val iconTop = itemView.top + (itemView.height - iconSize) / 2
                        val iconLeft = itemView.right - iconMargin - iconSize
                        val iconRight = itemView.right - iconMargin
                        val iconBottom = iconTop + iconSize
                        // Solo mostrar el icono cuando el swipe es suficiente
                        if (abs(dX) > iconSize + iconMargin) {
                            icon.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                            icon.draw(c)
                        }
                    }
                }
                // Limitar un poco el desplazamiento visual para sentir el “reveal”
                val limitedDx = min(0f, dX)
                super.onChildDraw(
                    c, recyclerView, viewHolder, limitedDx, dY, actionState, isCurrentlyActive
                )
            }
        }

        swipeHelper = ItemTouchHelper(callback).also { it.attachToRecyclerView(notificationsRecycler) }
    }

    private fun deleteNotificationAt(position: Int) {
        val currentAdapter = adapter ?: return
        val notification = currentAdapter.getItem(position) ?: return
        val notificationId = notification._id
        if (notificationId.isNullOrBlank()) {
            currentAdapter.notifyItemChanged(position)
            Utils.buildOkDialog(this, getString(R.string.notifications_delete_error_msg))
            return
        }

        // Quitar de inmediato (UX Gmail) y sincronizar con API
        currentAdapter.removeAt(position)
        updateEmptyState()

        ApiInvetek.deleteNotification(this, notificationId, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {}

            override fun onResponse() {}

            override fun onError(error: String?) {
                // Si falla, reconsultar listado para no desincronizar
                Utils.buildOkDialog(
                    this@NotificationsActivity,
                    error ?: getString(R.string.notifications_delete_error_msg)
                )
                getNotifications()
            }
        })
    }

    private fun confirmClearAll() {
        if (adapter == null || adapter!!.isEmpty()) {
            return
        }
        Utils.buildActionDialog(
            this,
            getString(R.string.notifications_clear_all_confirmation_msg),
            object : Utils.OnDialogActionInteraction {
                override fun onDialogAction() {
                    clearAllNotifications()
                }
            }
        )
    }

    private fun clearAllNotifications() {
        isLoading()
        ApiInvetek.deleteAllNotifications(this, object : ApiInvetek.RequestListener<JsonElement?> {
            override fun onSuccess(response: JsonElement?) {
                adapter?.clearAll()
                updateEmptyState()
            }

            override fun onResponse() {
                isDone()
            }

            override fun onError(error: String?) {
                Utils.buildOkDialog(
                    this@NotificationsActivity,
                    error ?: getString(R.string.notifications_delete_error_msg)
                )
            }
        })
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
