package com.app.pocketticket;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.io.File;

public class InicioFragment extends Fragment implements PantallaRecargable {

    private static final String KEY_URI = "foto_uri";
    private static final String KEY_RUTA = "foto_ruta";

    private TextView tvSaldo;
    private TextView tvResumen;
    private TextView tvUsuarioNombre;

    private DatabaseHelper db;
    private ActivityResultLauncher<Uri> lanzadorCamara;
    private ActivityResultLauncher<String> lanzadorPermiso;

    @Nullable
    private Uri uriPendiente;

    @Nullable
    private File archivoPendiente;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = DatabaseHelper.getInstancia(requireContext());

        lanzadorCamara = registerForActivityResult(
                new ActivityResultContracts.TakePicture(), this::procesarFoto);

        lanzadorPermiso = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), concedido -> {
                    if (concedido) {
                        abrirCamara();
                    } else {
                        mostrarDialogoPermiso();
                    }
                });

        if (savedInstanceState != null) {
            String uri = savedInstanceState.getString(KEY_URI);
            String ruta = savedInstanceState.getString(KEY_RUTA);
            if (uri != null) {
                uriPendiente = Uri.parse(uri);
            }
            if (ruta != null) {
                archivoPendiente = new File(ruta);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvSaldo = view.findViewById(R.id.tvSaldo);
        tvResumen = view.findViewById(R.id.tvResumen);
        tvUsuarioNombre = view.findViewById(R.id.tvUsuarioNombre);

        Button btnTomarFoto = view.findViewById(R.id.btnTomarFoto);
        Button btnGastoManual = view.findViewById(R.id.btnGastoManual);
        Button btnAgregarSaldo = view.findViewById(R.id.btnAgregarSaldo);

        btnTomarFoto.setOnClickListener(v -> solicitarCamara());
        btnGastoManual.setOnClickListener(v -> abrirFormulario(null));
        btnAgregarSaldo.setOnClickListener(v -> mostrarDialogoSaldo());

        recargar();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (uriPendiente != null) {
            outState.putString(KEY_URI, uriPendiente.toString());
        }
        if (archivoPendiente != null) {
            outState.putString(KEY_RUTA, archivoPendiente.getAbsolutePath());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        recargar();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            recargar();
        }
    }

    @Override
    public void recargar() {
        if (getView() == null) {
            return;
        }

        long id = Sesion.obtenerUsuarioValido(requireContext());
        Usuario usuario = db.obtenerUsuario(id);
        if (usuario == null) {
            return;
        }

        double gastado = db.obtenerTotalGastosDeUsuario(id);
        double saldo = usuario.getSaldo() - gastado;

        tvSaldo.setText(Montos.formatear(saldo));
        tvSaldo.setTextColor(ContextCompat.getColor(requireContext(),
                saldo < 0 ? R.color.rojo_claro : R.color.blanco));

        int cantidad = db.contarGastosDeUsuario(id);
        tvResumen.setText(getString(R.string.saldo_resumen, cantidad,
                Montos.formatear(gastado)));

        tvUsuarioNombre.setText(getString(R.string.usuario_boton, usuario.getNombre()));
    }

    private void solicitarCamara() {
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            lanzadorPermiso.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamara() {
        File archivo;
        Uri uri;

        try {
            archivo = FotoUtils.crearArchivo(requireContext());
            if (archivo == null) {
                toast(R.string.error_crear_foto);
                return;
            }

            uri = FotoUtils.uriPara(requireContext(), archivo);
        } catch (Exception e) {
            limpiarPendiente();
            toast(R.string.error_crear_foto);
            return;
        }

        archivoPendiente = archivo;
        uriPendiente = uri;

        try {
            lanzadorCamara.launch(uri);
        } catch (Exception e) {
            limpiarPendiente();
            toast(R.string.sin_camara);
        }
    }

    private void procesarFoto(boolean guardada) {
        if (!fotoValida()) {
            limpiarPendiente();
            toast(R.string.foto_no_guardada);
            return;
        }

        String uri = uriPendiente.toString();
        String ruta = archivoPendiente.getAbsolutePath();

        uriPendiente = null;
        archivoPendiente = null;

        abrirFormulario(new String[]{uri, ruta});
    }

    private void abrirFormulario(@Nullable String[] foto) {
        Intent intent = new Intent(requireContext(), NuevoGastoActivity.class);
        if (foto != null) {
            intent.putExtra(NuevoGastoActivity.EXTRA_FOTO_URI, foto[0]);
            intent.putExtra(NuevoGastoActivity.EXTRA_FOTO_RUTA, foto[1]);
        }
        startActivity(intent);
    }

    private boolean fotoValida() {
        return archivoPendiente != null
                && archivoPendiente.exists()
                && archivoPendiente.length() > 0
                && uriPendiente != null;
    }

    private void limpiarPendiente() {
        FotoUtils.borrar(archivoPendiente);
        archivoPendiente = null;
        uriPendiente = null;
    }

    private void mostrarDialogoSaldo() {
        final long id = Sesion.obtenerUsuarioValido(requireContext());

        final View vista = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_agregar_saldo, null);

        final EditText etMonto = vista.findViewById(R.id.etMontoSaldo);
        final Button btnCancelar = vista.findViewById(R.id.btnCancelarSaldo);
        final Button btnAgregar = vista.findViewById(R.id.btnAgregarSaldo);

        final AlertDialog dialogo = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_titulo_saldo)
                .setView(vista)
                .setCancelable(true)
                .create();

        btnCancelar.setOnClickListener(v -> dialogo.dismiss());

        btnAgregar.setOnClickListener(v -> {
            etMonto.setError(null);

            double monto = Montos.parsear(textoDe(etMonto));
            if (!Montos.valido(monto)) {
                etMonto.setError(getString(R.string.error_monto));
                etMonto.requestFocus();
                return;
            }

            if (!db.sumarSaldoUsuario(id, monto)) {
                toast(R.string.error_saldo);
                return;
            }

            dialogo.dismiss();
            recargar();
            toast(R.string.saldo_agregado);
        });

        dialogo.show();
        etMonto.requestFocus();
    }

    private void mostrarDialogoPermiso() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.permiso_camara_titulo)
                .setMessage(R.string.permiso_camara_mensaje)
                .setPositiveButton(R.string.abrir_ajustes,
                        (d, w) -> abrirAjustes())
                .setNegativeButton(R.string.cerrar, null)
                .show();
    }

    private void abrirAjustes() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", requireContext().getPackageName(), null));
        startActivity(intent);
    }

    private static String textoDe(@NonNull EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private void toast(int mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }
}
