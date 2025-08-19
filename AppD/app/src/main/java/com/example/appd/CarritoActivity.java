package com.example.appd;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;

public class CarritoActivity extends AppCompatActivity {

    private LinearLayout layoutCarrito;
    private TextView tvTotal;
    private double totalCompra = 0.0;
    private int idUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carrito);

        // Obtener el ID del usuario desde la actividad anterior
        idUsuario = getIntent().getIntExtra("id_usuario", -1);
        if (idUsuario == -1) {
            Toast.makeText(this, "Error: No se encontró el ID del usuario", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Enlazar vistas
        layoutCarrito = findViewById(R.id.layoutCarrito);
        tvTotal = findViewById(R.id.tv_total);

        // Botón Finalizar Pedido
        Button btnFinalizar = findViewById(R.id.btn_comprar);
        btnFinalizar.setOnClickListener(v -> procesarPedido());

        // Botón Cancelar Pedido
        Button btnCancelar = findViewById(R.id.btn_cancelar);
        btnCancelar.setOnClickListener(v -> cancelarPedido());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cargar productos del carrito cada vez que la actividad se reactive
        cargarCarrito();
    }

    private void cargarCarrito() {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/get_carrito.php?id_usuario=" + idUsuario);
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

                runOnUiThread(() -> procesarCarrito(result.toString()));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar el carrito", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void procesarCarrito(String data) {
        layoutCarrito.removeAllViews(); // Limpiar vista
        totalCompra = 0.0;

        try {
            JSONObject jsonResponse = new JSONObject(data);
            if (!jsonResponse.getString("status").equals("success")) {
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar el carrito", Toast.LENGTH_SHORT).show());
                return;
            }

            JSONObject userData = jsonResponse.getJSONObject("userData");
            JSONArray jsonArray = jsonResponse.getJSONArray("products");

            // Mostrar datos del usuario
            TextView tvUserData = new TextView(this);
            tvUserData.setText(
                    "Nombre: " + userData.getString("nombre") + " " + userData.getString("apellidos") + "\n" +
                            "Domicilio: " + userData.getString("domicilio") + "\n" +
                            "Correo: " + userData.getString("correo") + "\n" +
                            "Teléfono: " + userData.getString("telefono")
            );
            tvUserData.setTextSize(16);
            tvUserData.setTextColor(0xFF2C3E50);
            layoutCarrito.addView(tvUserData);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject producto = jsonArray.getJSONObject(i);

                String nombre = producto.getString("nombre");
                int cantidad = producto.getInt("cantidad");
                double precio = producto.getDouble("precio");
                int id_producto = producto.getInt("id");

                // Calcular subtotal
                double subtotal = cantidad * precio;
                totalCompra += subtotal;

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
                TextView tvNombre = new TextView(this);
                tvNombre.setText("Producto: " + nombre);
                tvNombre.setTextSize(18);
                tvNombre.setTextColor(0xFF2C3E50);

                // Cantidad actual
                TextView tvCantidad = new TextView(this);
                tvCantidad.setText("Cantidad: " + cantidad);
                tvCantidad.setTextSize(16);
                tvCantidad.setTextColor(0xFF34495E);

                // Campo para editar la cantidad
                EditText etNuevaCantidad = new EditText(this);
                etNuevaCantidad.setHint("Nueva cantidad");
                etNuevaCantidad.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                etNuevaCantidad.setTextSize(16);
                etNuevaCantidad.setTextColor(0xFF34495E);
                etNuevaCantidad.setPadding(8, 8, 8, 8);

                // Botón para actualizar la cantidad
                Button btnActualizar = new Button(this);
                btnActualizar.setText("Actualizar");
                btnActualizar.setBackgroundColor(0xFF27AE60);
                btnActualizar.setTextColor(0xFFFFFFFF);
                btnActualizar.setOnClickListener(v -> {
                    String nuevaCantidadStr = etNuevaCantidad.getText().toString().trim();
                    if (!nuevaCantidadStr.isEmpty()) {
                        int nuevaCantidad = Integer.parseInt(nuevaCantidadStr);
                        if (nuevaCantidad > 0) { // Permitir cualquier cantidad mayor que cero
                            actualizarCantidadProducto(id_producto, nuevaCantidad);
                        } else {
                            Toast.makeText(this, "La nueva cantidad debe ser mayor que cero", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Por favor, ingresa una cantidad válida", Toast.LENGTH_SHORT).show();
                    }
                });

                // Precio Unitario
                TextView tvPrecio = new TextView(this);
                tvPrecio.setText("Precio Unitario: $" + precio);
                tvPrecio.setTextSize(16);
                tvPrecio.setTextColor(0xFF34495E);

                // Subtotal
                TextView tvSubtotal = new TextView(this);
                tvSubtotal.setText("Subtotal: $" + subtotal);
                tvSubtotal.setTextSize(16);
                tvSubtotal.setTextColor(0xFF27AE60);

                // Botón para quitar el producto
                Button btnQuitar = new Button(this);
                btnQuitar.setText("Quitar");
                btnQuitar.setBackgroundColor(0xFFF44336);
                btnQuitar.setTextColor(0xFFFFFFFF);
                btnQuitar.setOnClickListener(v -> quitarProducto(id_producto));

                // Añadir vistas al layout
                itemLayout.addView(tvNombre);
                itemLayout.addView(tvCantidad);
                itemLayout.addView(etNuevaCantidad);
                itemLayout.addView(btnActualizar);
                itemLayout.addView(tvPrecio);
                itemLayout.addView(tvSubtotal);
                itemLayout.addView(btnQuitar);

                layoutCarrito.addView(itemLayout);
            }

            // Actualizar el total
            tvTotal.setText("Total: $" + totalCompra);
        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() -> Toast.makeText(this, "Error al procesar el carrito", Toast.LENGTH_SHORT).show());
        }
    }

    private void actualizarCantidadProducto(int idProducto, int nuevaCantidad) {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/actualizar_cantidad_carrito.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_usuario=" + idUsuario + "&id_producto=" + idProducto + "&nueva_cantidad=" + nuevaCantidad;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    runOnUiThread(() -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response.toString());
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");

                            if (status.equals("success")) {
                                Toast.makeText(this, "Cantidad actualizada correctamente", Toast.LENGTH_SHORT).show();
                                cargarCarrito(); // Recargar el carrito para actualizar la vista
                            } else {
                                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta del servidor", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al actualizar la cantidad", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void quitarProducto(int idProducto) {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/quitar_producto_carrito.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_usuario=" + idUsuario + "&id_producto=" + idProducto;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    runOnUiThread(() -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response.toString());
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");

                            if (status.equals("success")) {
                                Toast.makeText(this, "Producto quitado del carrito", Toast.LENGTH_SHORT).show();
                                cargarCarrito(); // Recargar el carrito para actualizar la vista
                            } else {
                                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta del servidor", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al quitar el producto", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void procesarPedido() {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor

                // Paso 1: Obtener los datos del carrito
                URL urlCarrito = new URL("http://" + IP + "/Abarr/get_carrito.php?id_usuario=" + idUsuario);
                HttpURLConnection connCarrito = (HttpURLConnection) urlCarrito.openConnection();
                connCarrito.setRequestMethod("GET");
                connCarrito.setConnectTimeout(5000);
                connCarrito.setReadTimeout(5000);

                BufferedReader readerCarrito = new BufferedReader(new InputStreamReader(connCarrito.getInputStream()));
                StringBuilder resultCarrito = new StringBuilder();
                String lineCarrito;

                while ((lineCarrito = readerCarrito.readLine()) != null) {
                    resultCarrito.append(lineCarrito).append("\n");
                }
                readerCarrito.close();

                JSONObject jsonResponseCarrito = new JSONObject(resultCarrito.toString());
                if (!jsonResponseCarrito.getString("status").equals("success")) {
                    runOnUiThread(() -> Toast.makeText(this, "Error al obtener el carrito", Toast.LENGTH_SHORT).show());
                    return;
                }

                JSONObject userData = jsonResponseCarrito.getJSONObject("userData");
                JSONArray productos = jsonResponseCarrito.getJSONArray("products");

                // Paso 2: Construir el mensaje de WhatsApp
                StringBuilder mensaje = new StringBuilder();
                mensaje.append("Datos del Cliente:\n");
                mensaje.append("Nombre: ").append(userData.getString("nombre")).append(" ")
                        .append(userData.getString("apellidos")).append("\n");
                mensaje.append("Domicilio: ").append(userData.getString("domicilio")).append("\n");
                mensaje.append("Correo: ").append(userData.getString("correo")).append("\n");
                mensaje.append("Teléfono: ").append(userData.getString("telefono")).append("\n\n");
                mensaje.append("Productos Comprados:\n");

                for (int i = 0; i < productos.length(); i++) {
                    JSONObject producto = productos.getJSONObject(i);
                    String nombre = producto.getString("nombre");
                    int cantidad = producto.getInt("cantidad");
                    double precio = producto.getDouble("precio");
                    double subtotal = cantidad * precio;

                    mensaje.append("- ").append(nombre).append(" x").append(cantidad)
                            .append(" ($").append(precio).append(") = $").append(subtotal).append("\n");

                    // Paso 3: Actualizar el stock del producto
                    int idProducto = producto.getInt("id");
                    actualizarStock(idProducto, cantidad);
                }

                mensaje.append("\nTOTAL: $").append(totalCompra);

                // Enviar mensaje de WhatsApp
                enviarMensajeWhatsApp(mensaje.toString());

                // Paso 4: Limpiar el carrito
                limpiarCarrito();

                runOnUiThread(() -> Toast.makeText(this, "Pedido enviado correctamente", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error al procesar el pedido", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void actualizarStock(int idProducto, int cantidad) {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/actualizar_stock.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_producto=" + idProducto + "&cantidad=" + cantidad;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String status = jsonResponse.getString("status");

                    if (!status.equals("success")) {
                        runOnUiThread(() -> Toast.makeText(this, "Error al actualizar el stock", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al actualizar el stock", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error al actualizar el stock", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void enviarMensajeWhatsApp(String mensaje) {
        try {
            String numeroTelefono = "+15598712087"; // Cambia esto por el número de WhatsApp deseado
            String urlWhatsApp = "https://wa.me/" + numeroTelefono + "?text=" + Uri.encode(mensaje);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(urlWhatsApp));
            startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() -> Toast.makeText(this, "Error al generar el mensaje de WhatsApp", Toast.LENGTH_SHORT).show());
        }
    }

    private void limpiarCarrito() {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/cancelar_pedido.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_usuario=" + idUsuario;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    String status = jsonResponse.getString("status");

                    if (!status.equals("success")) {
                        runOnUiThread(() -> Toast.makeText(this, "Error al limpiar el carrito", Toast.LENGTH_SHORT).show());
                    }
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al limpiar el carrito", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error al limpiar el carrito", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void cancelarPedido() {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9"; // Cambia esto por la IP de tu servidor
                URL url = new URL("http://" + IP + "/Abarr/cancelar_pedido.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_usuario=" + idUsuario;
                OutputStream os = conn.getOutputStream();
                os.write(postData.getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    runOnUiThread(() -> {
                        try {
                            JSONObject jsonResponse = new JSONObject(response.toString());
                            String status = jsonResponse.getString("status");
                            String message = jsonResponse.getString("message");

                            if (status.equals("success")) {
                                Toast.makeText(this, "Compra cancelada", Toast.LENGTH_SHORT).show();

                                // Redirigir al catálogo
                                Intent intent = new Intent(CarritoActivity.this, Catalogo2.class);
                                intent.putExtra("id_usuario", idUsuario);
                                startActivity(intent);
                                finish(); // Finalizar esta actividad
                            } else {
                                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta del servidor", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al cancelar el pedido", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}