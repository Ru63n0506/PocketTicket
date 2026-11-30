package com.app.pocketticket;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.NumberFormat;
import java.util.Locale;

public final class Montos {

    private Montos() {
    }

    public static double parsear(@Nullable String texto) {
        if (texto == null) {
            return -1d;
        }

        String limpio = texto.trim()
                .replace("$", "")
                .replace(" ", "")
                .replace(',', '.');

        if (limpio.isEmpty()) {
            return -1d;
        }

        try {
            return Double.parseDouble(limpio);
        } catch (NumberFormatException e) {
            return -1d;
        }
    }

    public static boolean valido(double monto) {
        return monto > 0d && !Double.isNaN(monto) && !Double.isInfinite(monto);
    }

    @NonNull
    public static String formatear(double monto) {
        return NumberFormat.getCurrencyInstance(new Locale("es", "MX")).format(monto);
    }
}
