package com.app.pocketticket;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_INICIO = "inicio";
    private static final String TAG_GASTOS = "gastos";
    private static final String TAG_USUARIO = "usuario";
    private static final String KEY_PANTALLA = "pantalla_activa";

    private static final String[] ETIQUETAS = new String[]{
            TAG_INICIO, TAG_GASTOS, TAG_USUARIO
    };

    private BottomNavigationView barraNavegacion;
    private String etiquetaActual = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        barraNavegacion = findViewById(R.id.barraNavegacion);
        configurarBarra();

        if (savedInstanceState == null) {
            crearPantallas();
            barraNavegacion.setSelectedItemId(R.id.nav_inicio);
        } else {
            etiquetaActual = savedInstanceState.getString(KEY_PANTALLA, TAG_INICIO);
            mostrarPantalla(etiquetaActual);
            barraNavegacion.setSelectedItemId(idDe(etiquetaActual));
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_PANTALLA, etiquetaActual);
    }

    @Override
    protected void onResume() {
        super.onResume();
        recargarPantallas();
    }

    public void recargarPantallas() {
        for (String etiqueta : ETIQUETAS) {
            Fragment fragmento = getSupportFragmentManager()
                    .findFragmentByTag(etiqueta);
            if (fragmento instanceof PantallaRecargable) {
                ((PantallaRecargable) fragmento).recargar();
            }
        }
    }

    private void configurarBarra() {
        barraNavegacion.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_inicio) {
                mostrarPantalla(TAG_INICIO);
                return true;
            }
            if (id == R.id.nav_gastos) {
                mostrarPantalla(TAG_GASTOS);
                return true;
            }
            if (id == R.id.nav_usuario) {
                mostrarPantalla(TAG_USUARIO);
                return true;
            }
            return false;
        });
    }

    private void crearPantallas() {
        InicioFragment inicio = new InicioFragment();
        HistorialFragment gastos = new HistorialFragment();
        UsuariosFragment usuario = new UsuariosFragment();

        getSupportFragmentManager().beginTransaction()
                .add(R.id.contenedorPantallas, inicio, TAG_INICIO)
                .add(R.id.contenedorPantallas, gastos, TAG_GASTOS)
                .add(R.id.contenedorPantallas, usuario, TAG_USUARIO)
                .hide(gastos)
                .hide(usuario)
                .commitNow();
    }

    private void mostrarPantalla(String etiqueta) {
        FragmentManager gestor = getSupportFragmentManager();
        Fragment destino = gestor.findFragmentByTag(etiqueta);

        if (destino == null) {
            return;
        }
        if (etiqueta.equals(etiquetaActual) && destino.isVisible()) {
            return;
        }

        FragmentTransaction transaccion = gestor.beginTransaction();
        for (String otra : ETIQUETAS) {
            if (otra.equals(etiqueta)) {
                continue;
            }
            Fragment fragmento = gestor.findFragmentByTag(otra);
            if (fragmento != null) {
                transaccion.hide(fragmento);
            }
        }

        if (!destino.isAdded()) {
            transaccion.add(R.id.contenedorPantallas, destino, etiqueta);
        } else {
            transaccion.show(destino);
        }
        transaccion.commitNow();

        etiquetaActual = etiqueta;

        if (destino instanceof PantallaRecargable) {
            ((PantallaRecargable) destino).recargar();
        }
    }

    private static int idDe(String etiqueta) {
        if (TAG_GASTOS.equals(etiqueta)) {
            return R.id.nav_gastos;
        }
        if (TAG_USUARIO.equals(etiqueta)) {
            return R.id.nav_usuario;
        }
        return R.id.nav_inicio;
    }
}
