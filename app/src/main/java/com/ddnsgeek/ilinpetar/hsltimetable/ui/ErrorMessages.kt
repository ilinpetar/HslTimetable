package com.ddnsgeek.ilinpetar.hsltimetable.ui

import android.content.Context
import com.ddnsgeek.ilinpetar.hsltimetable.R
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError

object ErrorMessages {

    fun text(context: Context, error: LoadError): String = when (error.kind) {
        LoadError.Kind.NOT_CONFIGURED -> context.getString(R.string.error_not_configured)
        LoadError.Kind.BAD_KEY -> context.getString(R.string.error_key)
        LoadError.Kind.RATE_LIMITED -> context.getString(R.string.error_rate_limited)
        LoadError.Kind.EMPTY_RESPONSE -> context.getString(R.string.error_empty_response)
        LoadError.Kind.NETWORK -> context.getString(R.string.error_network)
        LoadError.Kind.HTTP -> "HTTP ${error.detail}"
        LoadError.Kind.UNKNOWN -> error.detail ?: context.getString(R.string.error_unknown)
    }
}
