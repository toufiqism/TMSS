package com.banglatrac.tmss.utils

import androidx.annotation.StringRes

interface ResourceProvider {
    fun getString(@StringRes resId: Int, vararg args: Any = emptyArray()): String
}
