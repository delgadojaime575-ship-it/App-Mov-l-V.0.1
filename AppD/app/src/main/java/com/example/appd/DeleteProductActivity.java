package com.example.appd;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatTextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DeleteProductActivity extends Activity {

    private String URL_PHP;
    private LinearLayout layoutProductos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_product);

        // Detectar si es emulador o dispositivo real
        String IP;
        if (android.os.Build.FINGERPRINT.contains("generic") ||
                android.os.Build.MODEL.contains("google_sdk") ||
                android.os.Build.MODEL.contains("Emulator")) {
            IP = "10.0.2.2"; // Emulador
        } else {
            IP = "192.168.1.9"; // Dispositivo real
        }

        URL_PHP = "http://" + IP + "/Abarr/get_products.php";

        // Enlazar vistas
        layoutProductos = findViewById(R.id.layoutProductos);

        // Cargar productos
        cargarProductos();
    }

    private void cargarProductos() {
        new Thread(() -> {
            try {
                URL url = new URL(URL_PHP);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    result.append(line).append("\n");
                }
                reader.close();

                runOnUiThread(() -> procesarProductos(result.toString()));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void procesarProductos(String data) {
        layoutProductos.removeAllViews(); // Limpiar vista

        String[] lines = data.split("\n");
        for (String producto : lines) {
            producto = producto.trim();
            if (producto.isEmpty()) continue;

            String[] datos = producto.split("\\|");
            if (datos.length < 5) continue;

            String nombre = datos[0];
            String descripcion = datos[1];
            String stock = datos[2];
            String precio = datos[3];

            // Crear layout del producto
            LinearLayout itemLayout = new LinearLayout(this);
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(16, 16, 16, 16);
            itemLayout.setLayoutParams(params);

            // Nombre
            AppCompatTextView tvNombre = new AppCompatTextView(this);
            tvNombre.setText("Nombre: " + nombre);
            tvNombre.setTextSize(18);
            tvNombre.setTextColor(0xFF2C3E50);

            // Descripción
            AppCompatTextView tvDesc = new AppCompatTextView(this);
            tvDesc.setText("Descripción: " + descripcion);
            tvDesc.setTextSize(14);
            tvDesc.setTextColor(0xFF7F8C8D);

            // Stock
            AppCompatTextView tvStock = new AppCompatTextView(this);
            tvStock.setText("Stock: " + stock);
            tvStock.setTextSize(16);
            tvStock.setTextColor(0xFF34495E);

            // Precio
            AppCompatTextView tvPrecio = new AppCompatTextView(this);
            tvPrecio.setText("Precio: $" + precio);
            tvPrecio.setTextSize(16);
            tvPrecio.setTextColor(0xFF34495E);

            // Botón Eliminar
            Button btnEliminar = new Button(this);
            btnEliminar.setText("Eliminar");
            btnEliminar.setBackgroundColor(0xFFFF4444);
            btnEliminar.setTextColor(0xFFFFFFFF);
            btnEliminar.setOnClickListener(v -> mostrarDialogoConfirmacion(nombre));

            // Añadir vistas al layout
            itemLayout.addView(tvNombre);
            itemLayout.addView(tvDesc);
            itemLayout.addView(tvStock);
            itemLayout.addView(tvPrecio);
            itemLayout.addView(btnEliminar);

            layoutProductos.addView(itemLayout);
        }
    }

    // Método para mostrar el diálogo de confirmación
    private void mostrarDialogoConfirmacion(String nombre) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("¿Estás seguro de que deseas eliminar el producto '" + nombre + "'?");

        // Botón "Sí"
        builder.setPositiveButton("Sí", (dialog, which) -> {
            dialog.dismiss(); // Cerrar el diálogo
            eliminarProductoPorNombre(nombre); // Eliminar el producto por nombre
        });

        // Botón "No"
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss()); // Cerrar el diálogo

        // Mostrar el diálogo
        builder.show();
    }

    private void eliminarProductoPorNombre(String nombre) {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.1.9/Abarr/delete_product_by_name.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                // Enviar el nombre como parámetro POST
                String postData = "nombre=" + nombre;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                // Leer la respuesta del servidor
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    // Procesar la respuesta JSON
                    runOnUiThread(() -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response.toString());
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");

                            if (status.equals("success")) {
                                Toast.makeText(this, "Producto eliminado correctamente", Toast.LENGTH_SHORT).show();
                                cargarProductos(); // Recargar la lista
                            } else {
                                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta del servidor", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al eliminar el producto", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}