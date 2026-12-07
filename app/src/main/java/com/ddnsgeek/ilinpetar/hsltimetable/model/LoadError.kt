package com.ddnsgeek.ilinpetar.hsltimetable.model

import java.io.IOException

/** Why a refresh failed. Turned into user-facing text by the UI layer. */
data class LoadError(val kind: Kind, val detail: String? = null) {

    enum class Kind {
        NOT_CONFIGURED, BAD_KEY, RATE_LIMITED, EMPTY_RESPONSE, NETWORK, HTTP, UNKNOWN
    }

    companion object {
        fun of(kind: Kind) = LoadError(kind)

        fun fromHttp(code: Int) = when (code) {
            401, 403 -> of(Kind.BAD_KEY)
            429 -> of(Kind.RATE_LIMITED)
            else -> LoadError(Kind.HTTP, code.toString())
        }

        fun fromThrowable(t: Throwable) =
            if (t is IOException) of(Kind.NETWORK) else LoadError(Kind.UNKNOWN, t.localizedMessage)
    }
}
