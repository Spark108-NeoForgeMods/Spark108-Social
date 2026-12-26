package ru.spark108.social;

import com.google.gson.annotations.SerializedName;
import java.util.Locale;

public enum HaloAlignment {
    @SerializedName("contour") CONTOUR,
    @SerializedName("center") CENTER,
    @SerializedName("left") LEFT,
    @SerializedName("right") RIGHT;

    static HaloAlignment parse(String value) {
        try {
            return valueOf(value.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return CONTOUR;
        }
    }
}
