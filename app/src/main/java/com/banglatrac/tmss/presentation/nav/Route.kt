package com.banglatrac.tmss.presentation.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Login : Route

    @Serializable
    data object Dashboard : Route

    @Serializable
    data object RequisitionList : Route

    @Serializable
    data object NewRequisition : Route
}
