package com.xryloth.overencumbered.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class Text {
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    private Text() {
    }

    public static Component of(String raw) {
        return LEGACY.deserialize(raw == null ? "" : raw);
    }
}

