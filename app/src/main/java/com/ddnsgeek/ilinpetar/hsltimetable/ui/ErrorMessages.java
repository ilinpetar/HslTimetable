package com.ddnsgeek.ilinpetar.hsltimetable.ui;

import android.content.Context;
import com.ddnsgeek.ilinpetar.hsltimetable.R;
import com.ddnsgeek.ilinpetar.hsltimetable.model.LoadError;

public final class ErrorMessages {

    private ErrorMessages() {
    }

    public static String text(Context context, LoadError error) {
        return switch (error.kind()) {
            case NOT_CONFIGURED -> context.getString(R.string.error_not_configured);
            case BAD_KEY -> context.getString(R.string.error_key);
            case RATE_LIMITED -> context.getString(R.string.error_rate_limited);
            case EMPTY_RESPONSE -> context.getString(R.string.error_empty_response);
            case NETWORK -> context.getString(R.string.error_network);
            case HTTP -> "HTTP " + error.detail();
            case UNKNOWN -> error.detail() != null ? error.detail() : context.getString(R.string.error_unknown);
        };
    }
}
