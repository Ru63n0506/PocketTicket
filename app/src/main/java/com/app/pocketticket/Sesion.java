package com.app.pocketticket;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;

public final class Sesion {

    private static final String PREFS = "sesion";
    private static final String USUARIO_ID = "usuario_id";

    private Sesion() {
    }

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static long obtenerUsuarioId(Context contexto) {
        return preferencias(contexto).getLong(USUARIO_ID, -1L);
    }

    public static void guardarUsuarioId(Context contexto, long id) {
        preferencias(contexto).edit().putLong(USUARIO_ID, id).apply();
    }

    public static long obtenerUsuarioValido(Context contexto) {
        DatabaseHelper db = DatabaseHelper.getInstancia(contexto);
        long id = obtenerUsuarioId(contexto);

        if (db.obtenerUsuario(id) != null) {
            return id;
        }

        ArrayList<Usuario> usuarios = db.obtenerTodosLosUsuarios();
        long nuevo = usuarios.isEmpty()
                ? db.crearUsuario(contexto.getString(R.string.usuario_principal), "")
                : usuarios.get(0).getId();

        if (nuevo == -1) {
            return id;
        }

        guardarUsuarioId(contexto, nuevo);
        return nuevo;
    }
}
