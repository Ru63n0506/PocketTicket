package com.app.pocketticket;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class UbicacionHelper {

    public interface Callback {
        void onResultado(@Nullable String ubicacion);
    }

    private static final long ESPERA_MAXIMA_MS = 8000L;
    private static final long VIGENCIA_MS = 10L * 60L * 1000L;

    private UbicacionHelper() {
    }

    public static boolean tienePermiso(@NonNull Context contexto) {
        return ContextCompat.checkSelfPermission(contexto,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(contexto,
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public static void obtener(@NonNull Context contexto, @NonNull Callback callback) {
        final Context app = contexto.getApplicationContext();

        if (!tienePermiso(app)) {
            callback.onResultado(null);
            return;
        }

        final LocationManager gestor = (LocationManager)
                app.getSystemService(Context.LOCATION_SERVICE);
        if (gestor == null) {
            callback.onResultado(null);
            return;
        }

        Location reciente = ultimaConocida(gestor);
        if (reciente != null
                && System.currentTimeMillis() - reciente.getTime() <= VIGENCIA_MS) {
            resolver(app, reciente, callback);
            return;
        }

        final Handler manejador = new Handler(Looper.getMainLooper());
        final boolean[] terminado = new boolean[]{false};

        final Runnable respaldo = () -> {
            if (terminado[0]) {
                return;
            }
            terminado[0] = true;
            Location ultima = ultimaConocida(gestor);
            if (ultima != null) {
                resolver(app, ultima, callback);
            } else {
                callback.onResultado(null);
            }
        };

        manejador.postDelayed(respaldo, ESPERA_MAXIMA_MS);

        final LocationListener escucha = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                if (terminado[0]) {
                    return;
                }
                terminado[0] = true;
                manejador.removeCallbacks(respaldo);
                resolver(app, location, callback);
            }

            @Override
            public void onProviderEnabled(@NonNull String provider) {
            }

            @Override
            public void onProviderDisabled(@NonNull String provider) {
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {
            }
        };

        String proveedor = mejorProveedor(gestor);
        if (proveedor == null) {
            if (!terminado[0]) {
                terminado[0] = true;
                manejador.removeCallbacks(respaldo);
                Location ultima = ultimaConocida(gestor);
                if (ultima != null) {
                    resolver(app, ultima, callback);
                } else {
                    callback.onResultado(null);
                }
            }
            return;
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                gestor.getCurrentLocation(proveedor, null, app.getMainExecutor(),
                        location -> {
                            if (location != null) {
                                escucha.onLocationChanged(location);
                            }
                        });
            } else {
                gestor.requestSingleUpdate(proveedor, escucha, Looper.getMainLooper());
            }
        } catch (SecurityException | IllegalArgumentException e) {
            if (!terminado[0]) {
                terminado[0] = true;
                manejador.removeCallbacks(respaldo);
                callback.onResultado(null);
            }
        }
    }

    @Nullable
    private static String mejorProveedor(@NonNull LocationManager gestor) {
        try {
            if (gestor.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                return LocationManager.GPS_PROVIDER;
            }
            if (gestor.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                return LocationManager.NETWORK_PROVIDER;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    @Nullable
    private static Location ultimaConocida(@NonNull LocationManager gestor) {
        Location mejor = null;
        String[] proveedores = new String[]{
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
        };

        for (String proveedor : proveedores) {
            try {
                Location actual = gestor.getLastKnownLocation(proveedor);
                if (actual != null && (mejor == null || actual.getTime() > mejor.getTime())) {
                    mejor = actual;
                }
            } catch (SecurityException | IllegalArgumentException e) {
                return mejor;
            }
        }
        return mejor;
    }

    private static void resolver(@NonNull Context contexto,
                                 @NonNull Location location,
                                 @NonNull Callback callback) {
        final double latitud = location.getLatitude();
        final double longitud = location.getLongitude();

        new Thread(() -> {
            String texto = null;

            try {
                if (Geocoder.isPresent()) {
                    Geocoder geocodificador = new Geocoder(
                            contexto, Locale.getDefault());

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        texto = geocodificarModerno(geocodificador, latitud, longitud);
                    } else {
                        List<Address> lista = geocodificador.getFromLocation(
                                latitud, longitud, 1);
                        if (lista != null && !lista.isEmpty()) {
                            texto = textoCorto(lista.get(0));
                        }
                    }
                }
            } catch (Exception e) {
                texto = null;
            }

            final String resultado = texto != null && !texto.trim().isEmpty()
                    ? texto
                    : String.format(Locale.US, "%.4f, %.4f", latitud, longitud);

            new Handler(Looper.getMainLooper())
                    .post(() -> callback.onResultado(resultado));
        }).start();
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @Nullable
    private static String geocodificarModerno(@NonNull Geocoder geocodificador,
                                              double latitud,
                                              double longitud) throws Exception {
        final CountDownLatch pestillo = new CountDownLatch(1);
        final String[] resultado = new String[1];

        geocodificador.getFromLocation(latitud, longitud, 1,
                new Geocoder.GeocodeListener() {
                    @Override
                    public void onGeocode(@NonNull List<Address> direcciones) {
                        if (direcciones != null && !direcciones.isEmpty()) {
                            resultado[0] = textoCorto(direcciones.get(0));
                        }
                        pestillo.countDown();
                    }

                    @Override
                    public void onError(@Nullable String mensaje) {
                        pestillo.countDown();
                    }
                });

        pestillo.await(5, TimeUnit.SECONDS);
        return resultado[0];
    }

    @Nullable
    private static String textoCorto(@Nullable Address direccion) {
        if (direccion == null) {
            return null;
        }

        String lugar = direccion.getLocality();
        if (lugar == null || lugar.trim().isEmpty()) {
            lugar = direccion.getSubAdminArea();
        }
        if (lugar == null || lugar.trim().isEmpty()) {
            lugar = direccion.getAdminArea();
        }

        String detalle = direccion.getThoroughfare();
        if (detalle == null || detalle.trim().isEmpty()) {
            detalle = direccion.getFeatureName();
        }

        if (detalle != null && lugar != null && !detalle.equalsIgnoreCase(lugar)) {
            return detalle + ", " + lugar;
        }
        if (detalle != null && !detalle.trim().isEmpty()) {
            return detalle;
        }
        if (lugar != null && !lugar.trim().isEmpty()) {
            return lugar;
        }

        String linea = direccion.getAddressLine(0);
        return linea == null ? null : linea;
    }
}
