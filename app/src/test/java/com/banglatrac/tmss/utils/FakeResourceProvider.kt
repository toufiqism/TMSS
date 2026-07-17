package com.banglatrac.tmss.utils

class FakeResourceProvider : ResourceProvider {
    override fun getString(resId: Int, vararg args: Any): String =
        if (args.isEmpty()) "res_$resId" else "res_$resId(${args.joinToString(",")})"
}
