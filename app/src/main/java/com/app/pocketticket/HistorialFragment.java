package com.app.pocketticket;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistorialFragment extends Fragment
        implements GastoAdapter.OnGastoListener, PantallaRecargable {

    private static final int LIMITE_GASTOS = 100;

    private RecyclerView rvGastos;
    private TextView tvSinGastos;

    private DatabaseHelper db;
    private GastoAdapter adaptador;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = DatabaseHelper.getInstancia(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_historial, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvGastos = view.findViewById(R.id.rvGastos);
        tvSinGastos = view.findViewById(R.id.tvSinGastos);

        adaptador = new GastoAdapter(requireContext(), this);
        rvGastos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvGastos.setHasFixedSize(true);
        rvGastos.setAdapter(adaptador);

        recargar();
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
        if (adaptador == null || getView() == null) {
            return;
        }

        long id = Sesion.obtenerUsuarioValido(requireContext());
        ArrayList<Gasto> gastos = db.obtenerUltimosGastosDeUsuario(id, LIMITE_GASTOS);
        adaptador.actualizarLista(gastos);

        boolean vacio = gastos.isEmpty();
        tvSinGastos.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvGastos.setVisibility(vacio ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEliminar(@NonNull Gasto gasto) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialogo_eliminar_titulo)
                .setMessage(getString(R.string.dialogo_eliminar_mensaje,
                        gasto.getConcepto()))
                .setPositiveButton(R.string.eliminar, (d, w) -> eliminarGasto(gasto))
                .setNegativeButton(R.string.boton_cancelar, null)
                .show();
    }

    @Override
    public void onVerFoto(@NonNull Gasto gasto) {
        String imagenUri = gasto.getImagenUri();
        if (imagenUri == null || imagenUri.trim().isEmpty()) {
            toast(R.string.sin_foto);
            return;
        }

        Bitmap bitmap = ImagenUtils.cargarBitmap(requireContext(),
                Uri.parse(imagenUri), 1200);
        if (bitmap == null) {
            toast(R.string.sin_foto);
            return;
        }

        View vista = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_ver_foto, null);

        ImageView ivFoto = vista.findViewById(R.id.ivFotoGrande);
        Button btnCerrar = vista.findViewById(R.id.btnCerrarFoto);

        ivFoto.setImageBitmap(bitmap);

        final AlertDialog dialogo = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.ver_ticket_titulo)
                .setView(vista)
                .create();

        btnCerrar.setOnClickListener(v -> dialogo.dismiss());
        dialogo.show();
    }

    private void eliminarGasto(@NonNull Gasto gasto) {
        long id = Sesion.obtenerUsuarioValido(requireContext());

        if (!db.eliminarGasto(id, gasto.getId())) {
            toast(R.string.error_eliminar);
            return;
        }

        FotoUtils.borrarPorUri(requireContext(), gasto.getImagenUri());
        recargar();
        toast(R.string.gasto_eliminado);
    }

    private void toast(int mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }
}
