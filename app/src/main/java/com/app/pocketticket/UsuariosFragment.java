package com.app.pocketticket;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class UsuariosFragment extends Fragment implements PantallaRecargable {

    private Spinner spUsuarios;

    private DatabaseHelper db;
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private long usuarioActivoId;
    private boolean cargando;

    private final AdapterView.OnItemSelectedListener escuchaUsuarios =
            new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view,
                                           int position, long id) {
                    if (cargando || position >= usuarios.size()) {
                        return;
                    }

                    Usuario elegido = usuarios.get(position);
                    if (elegido.getId() == usuarioActivoId) {
                        return;
                    }

                    usuarioActivoId = elegido.getId();
                    Sesion.guardarUsuarioId(requireContext(), usuarioActivoId);

                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).recargarPantallas();
                    }
                    toast(getString(R.string.usuario_cambiado, elegido.getNombre()));
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            };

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
        return inflater.inflate(R.layout.fragment_usuarios, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        spUsuarios = view.findViewById(R.id.spUsuarios);
        Button btnAgregar = view.findViewById(R.id.btnAgregarUsuario);
        Button btnEditar = view.findViewById(R.id.btnEditarUsuario);
        Button btnEliminar = view.findViewById(R.id.btnEliminarUsuario);

        spUsuarios.setOnItemSelectedListener(escuchaUsuarios);

        btnAgregar.setOnClickListener(v -> mostrarDialogoUsuario(null));
        btnEditar.setOnClickListener(v -> mostrarDialogoUsuario(usuarioActual()));
        btnEliminar.setOnClickListener(v -> confirmarEliminar());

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
        if (spUsuarios == null || getView() == null) {
            return;
        }

        usuarios = db.obtenerTodosLosUsuarios();
        usuarioActivoId = Sesion.obtenerUsuarioValido(requireContext());

        ArrayList<String> nombres = new ArrayList<>();
        int seleccion = 0;

        for (int i = 0; i < usuarios.size(); i++) {
            Usuario usuario = usuarios.get(i);
            nombres.add(usuario.getNombre());
            if (usuario.getId() == usuarioActivoId) {
                seleccion = i;
            }
        }

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, nombres);
        adaptador.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        cargando = true;
        spUsuarios.setAdapter(adaptador);
        spUsuarios.setSelection(seleccion, false);
        cargando = false;
    }

    @Nullable
    private Usuario usuarioActual() {
        long id = Sesion.obtenerUsuarioValido(requireContext());
        Usuario usuario = db.obtenerUsuario(id);
        usuarioActivoId = id;
        return usuario;
    }

    private void mostrarDialogoUsuario(@Nullable final Usuario usuario) {
        final boolean editando = usuario != null;

        final View vista = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_usuario, null);

        final EditText etNombre = vista.findViewById(R.id.etNombreUsuario);
        final EditText etCorreo = vista.findViewById(R.id.etCorreoUsuario);
        final Button btnCancelar = vista.findViewById(R.id.btnCancelarUsuario);
        final Button btnGuardar = vista.findViewById(R.id.btnGuardarUsuario);

        if (editando) {
            etNombre.setText(usuario.getNombre());
            String correo = usuario.getCorreo();
            etCorreo.setText(correo == null ? "" : correo);
        }

        final AlertDialog dialogo = new AlertDialog.Builder(requireContext())
                .setTitle(editando
                        ? R.string.dialog_titulo_usuario_editar
                        : R.string.dialog_titulo_usuario_nuevo)
                .setView(vista)
                .setCancelable(true)
                .create();

        btnCancelar.setOnClickListener(v -> dialogo.dismiss());

        btnGuardar.setOnClickListener(v -> {
            etNombre.setError(null);

            String nombre = textoDe(etNombre);
            if (nombre.isEmpty()) {
                etNombre.setError(getString(R.string.error_nombre));
                etNombre.requestFocus();
                return;
            }

            String correo = textoDe(etCorreo);

            if (editando) {
                if (!db.actualizarUsuario(usuario.getId(), nombre, correo)) {
                    toast(R.string.error_guardar_usuario);
                    return;
                }
                dialogo.dismiss();
                recargar();
                notificarActividad();
                toast(R.string.usuario_actualizado);
            } else {
                long id = db.crearUsuario(nombre, correo);
                if (id == -1) {
                    toast(R.string.error_guardar_usuario);
                    return;
                }
                usuarioActivoId = id;
                Sesion.guardarUsuarioId(requireContext(), id);
                dialogo.dismiss();
                recargar();
                notificarActividad();
                toast(R.string.usuario_agregado);
            }
        });

        dialogo.show();

        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        etNombre.requestFocus();
    }

    private void confirmarEliminar() {
        Usuario usuario = usuarioActual();
        if (usuario == null) {
            return;
        }

        if (db.contarUsuarios() <= 1) {
            toast(R.string.error_ultimo_usuario);
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialogo_eliminar_usuario_titulo)
                .setMessage(getString(R.string.dialogo_eliminar_usuario_mensaje,
                        usuario.getNombre()))
                .setPositiveButton(R.string.eliminar, (d, w) -> eliminarUsuario(usuario))
                .setNegativeButton(R.string.boton_cancelar, null)
                .show();
    }

    private void eliminarUsuario(@NonNull Usuario usuario) {
        ArrayList<Gasto> gastos = db.obtenerGastosDeUsuario(usuario.getId());

        if (!db.eliminarUsuario(usuario.getId(), usuario.getId())) {
            toast(R.string.error_eliminar_usuario);
            return;
        }

        for (Gasto gasto : gastos) {
            FotoUtils.borrarPorUri(requireContext(), gasto.getImagenUri());
        }

        ArrayList<Usuario> restantes = db.obtenerTodosLosUsuarios();
        long nuevo = restantes.isEmpty()
                ? db.crearUsuario(getString(R.string.usuario_principal), "")
                : restantes.get(0).getId();

        if (nuevo == -1) {
            toast(R.string.error_usuario);
            return;
        }

        usuarioActivoId = nuevo;
        Sesion.guardarUsuarioId(requireContext(), nuevo);
        recargar();
        notificarActividad();
        toast(R.string.usuario_eliminado);
    }

    private void notificarActividad() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).recargarPantallas();
        }
    }

    private static String textoDe(@NonNull EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private void toast(int mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    private void toast(String mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show();
    }
}
