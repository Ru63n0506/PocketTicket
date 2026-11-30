package com.app.pocketticket;

import android.Manifest;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class NuevoGastoActivity extends AppCompatActivity {

    public static final String EXTRA_FOTO_URI = "foto_uri";
    public static final String EXTRA_FOTO_RUTA = "foto_ruta";

    private EditText etConcepto;
    private EditText etMonto;
    private TextView tvUbicacion;

    private DatabaseHelper db;
    private long usuarioId;
    private String imagenUri;
    private String rutaFoto;
    private String ubicacion;
    private boolean guardado;

    private ActivityResultLauncher<String[]> lanzadorPermisos;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nuevo_gasto);

        db = DatabaseHelper.getInstancia(this);
        usuarioId = Sesion.obtenerUsuarioValido(this);

        Intent intent = getIntent();
        imagenUri = intent.getStringExtra(EXTRA_FOTO_URI);
        rutaFoto = intent.getStringExtra(EXTRA_FOTO_RUTA);

        etConcepto = findViewById(R.id.etConcepto);
        etMonto = findViewById(R.id.etMonto);
        tvUbicacion = findViewById(R.id.tvUbicacion);

        configurarPermisos();
        mostrarFoto();

        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnCancelar = findViewById(R.id.btnCancelar);

        btnGuardar.setOnClickListener(v -> guardar());
        btnCancelar.setOnClickListener(v -> cancelar());

        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        cancelar();
                    }
                });

        buscarUbicacion();
    }

    private void configurarPermisos() {
        lanzadorPermisos = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                this::procesarPermisos);
    }

    private void mostrarFoto() {
        if (imagenUri == null || imagenUri.trim().isEmpty()) {
            return;
        }

        ImageView preview = findViewById(R.id.imgPreviewTicket);
        Bitmap bitmap = ImagenUtils.cargarBitmap(this, Uri.parse(imagenUri), 800);

        if (bitmap != null) {
            preview.setImageBitmap(bitmap);
            preview.setVisibility(View.VISIBLE);
        }
    }

    private void buscarUbicacion() {
        if (UbicacionHelper.tienePermiso(this)) {
            pedirUbicacion();
        } else {
            lanzadorPermisos.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    private void procesarPermisos(@NonNull Map<String, Boolean> resultado) {
        boolean concedido = false;
        for (Boolean valor : resultado.values()) {
            if (Boolean.TRUE.equals(valor)) {
                concedido = true;
            }
        }

        if (concedido) {
            pedirUbicacion();
        } else {
            tvUbicacion.setText(R.string.ubicacion_no_disponible);
        }
    }

    private void pedirUbicacion() {
        tvUbicacion.setText(R.string.ubicacion_obteniendo);
        UbicacionHelper.obtener(this, texto -> {
            ubicacion = texto;
            tvUbicacion.setText(texto == null || texto.trim().isEmpty()
                    ? getString(R.string.ubicacion_no_disponible)
                    : texto);
        });
    }

    private void guardar() {
        etConcepto.setError(null);
        etMonto.setError(null);

        String concepto = textoDe(etConcepto);
        if (concepto.isEmpty()) {
            etConcepto.setError(getString(R.string.error_concepto));
            etConcepto.requestFocus();
            return;
        }

        double monto = Montos.parsear(textoDe(etMonto));
        if (!Montos.valido(monto)) {
            etMonto.setError(getString(R.string.error_monto));
            etMonto.requestFocus();
            return;
        }

        Usuario usuario = db.obtenerUsuario(usuarioId);
        if (usuario != null) {
            double gastado = db.obtenerTotalGastosDeUsuario(usuarioId);
            double disponible = usuario.getSaldo() - gastado;
            if (monto > disponible) {
                toast(getString(R.string.error_saldo_insuficiente,
                        Montos.formatear(disponible)));
                etMonto.requestFocus();
                return;
            }
        }

        long id = db.insertarGasto(usuarioId, concepto, monto,
                fechaActual(), imagenUri, ubicacion);

        if (id == -1) {
            toast(R.string.error_guardar);
            return;
        }

        guardado = true;
        toast(R.string.gasto_guardado);
        finish();
    }

    private void cancelar() {
        if (!guardado && rutaFoto != null) {
            FotoUtils.borrar(new File(rutaFoto));
        }
        finish();
    }

    @NonNull
    private static String textoDe(@NonNull EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    @NonNull
    private static String fechaActual() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());
    }

    private void toast(int mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    private void toast(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}
