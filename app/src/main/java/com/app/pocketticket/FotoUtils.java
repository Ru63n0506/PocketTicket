package com.app.pocketticket;

import android.content.Context;
import android.net.Uri;
import android.os.Environment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class FotoUtils {

    private static final String CARPETA = "tickets";
    private static final String SUFIJO = ".fileprovider";

    private FotoUtils() {
    }

    @Nullable
    public static File crearArchivo(@NonNull Context contexto) throws IOException {
        String marca = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
                .format(new Date());
        String nombre = "TICKET_" + marca + ".jpg";

        File carpeta = contexto.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (carpeta != null) {
            carpeta = new File(carpeta, CARPETA);
        } else {
            carpeta = new File(contexto.getFilesDir(), CARPETA);
        }

        if (!carpeta.exists() && !carpeta.mkdirs()) {
            return null;
        }

        return new File(carpeta, nombre);
    }

    @NonNull
    public static Uri uriPara(@NonNull Context contexto, @NonNull File archivo) {
        return FileProvider.getUriForFile(contexto,
                contexto.getPackageName() + SUFIJO, archivo);
    }

    public static void borrar(@Nullable File archivo) {
        if (archivo != null && archivo.exists()) {
            archivo.delete();
        }
    }

    public static void borrarPorUri(@NonNull Context contexto, @Nullable String imagenUri) {
        if (imagenUri == null || imagenUri.trim().isEmpty()) {
            return;
        }

        String nombre;
        try {
            nombre = Uri.parse(imagenUri).getLastPathSegment();
        } catch (Exception e) {
            return;
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }

        File externa = contexto.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File[] carpetas = new File[]{
                externa == null ? null : new File(externa, CARPETA),
                new File(contexto.getFilesDir(), CARPETA),
                new File(contexto.getCacheDir(), CARPETA)
        };

        for (File carpeta : carpetas) {
            if (carpeta == null) {
                continue;
            }
            File archivo = new File(carpeta, nombre);
            if (archivo.exists()) {
                archivo.delete();
            }
        }
    }
}
