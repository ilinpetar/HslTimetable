package com.ddnsgeek.ilinpetar.hsltimetable.model;

import java.io.IOException;

/** Why a refresh failed. Turned into user-facing text by the UI layer. */
public record LoadError(Kind kind, String detail) {

    public enum Kind {
        NOT_CONFIGURED, BAD_KEY, RATE_LIMITED, EMPTY_RESPONSE, NETWORK, HTTP, UNKNOWN
    }

    public static LoadError of(Kind kind) {
        return new LoadError(kind, null);
    }

    public static LoadError fromHttp(int code) {
        return switch (code) {
            case 401, 403 -> of(Kind.BAD_KEY);
            case 429 -> of(Kind.RATE_LIMITED);
            default -> new LoadError(Kind.HTTP, String.valueOf(code));
        };
    }

    public static LoadError fromThrowable(Throwable t) {
        return t instanceof IOException ? of(Kind.NETWORK) : new LoadError(Kind.UNKNOWN, t.getLocalizedMessage());
    }
}
