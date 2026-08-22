package com.iteknia.minomina.models

data class Notification(
    var _id: String? = null,
    var title: String = "",
    var msg: String = "",
    var createdDate: String = "",
    var isRead: Boolean = false
)
