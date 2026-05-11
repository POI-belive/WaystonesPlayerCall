package com.nekocoffee.waystonesplayercall.store;

public enum TeleportRequestMode {
    ACCEPT_ALL,
    DENY_ALL,
    ASK_EACH;

    public TeleportRequestMode next() {
        TeleportRequestMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static TeleportRequestMode byOrdinal(int ordinal) {
        TeleportRequestMode[] values = values();
        if (ordinal < 0 || ordinal >= values.length) {
            return ACCEPT_ALL;
        }

        return values[ordinal];
    }
}
