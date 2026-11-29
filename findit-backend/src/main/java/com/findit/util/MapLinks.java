package com.findit.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class MapLinks {
    private MapLinks() {}

    /** Google Maps link from GPS coordinates, or from a manual place name. */
    public static String of(Double lat, Double lng, String label) {
        if (lat != null && lng != null) {
            return "https://www.google.com/maps?q=" + lat + "," + lng;
        }
        if (label != null && !label.isBlank()) {
            return "https://www.google.com/maps/search/?api=1&query=" + URLEncoder.encode(label, StandardCharsets.UTF_8);
        }
        return null;
    }
}
