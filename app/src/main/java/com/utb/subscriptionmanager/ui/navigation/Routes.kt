package com.utb.subscriptionmanager.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object OverviewRoute

@Serializable
data object StatsRoute

@Serializable
data class DetailRoute(val subscriptionId: Long? = null)
