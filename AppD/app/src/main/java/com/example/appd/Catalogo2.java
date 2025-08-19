package com.example.appd;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.content.Intent;
import java.io.OutputStream;

public class Catalogo2 extends AppCompatActivity {

    private String URL_PHP;
    private LinearLayout layoutProductos;
    private int idUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo2);

        idUsuario = getIntent().getIntExtra("id_usuario", -1);
        if (idUsuario == -1) {
            Toast.makeText(this, "Error: No se encontró el ID del usuario", Toast.LENGTH_SHORT).show();
            finish();
        }

        String IP = "192.168.1.9";
        URL_PHP = "http://" + IP + "/Abarr/get_products_with_image.php";

        layoutProductos = findViewById(R.id.layoutProductos);

        Button btnVolver = findViewById(R.id.btn_volver);
        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(Catalogo2.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        Button btnVerCarrito = findViewById(R.id.btn_ver_carrito);
        btnVerCarrito.setOnClickListener(v -> {
            Intent intent = new Intent(Catalogo2.this, CarritoActivity.class);
            intent.putExtra("id_usuario", idUsuario);
            startActivity(intent);
        });

        // Botón Cerrar Sesión
        Button btnCerrarSesion = findViewById(R.id.btn_cerrar_sesion);
        btnCerrarSesion.setOnClickListener(v -> {
            Intent intent = new Intent(Catalogo2.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Finaliza esta actividad para que no se pueda regresar aquí con "Atrás"
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cargar productos automáticamente cuando la actividad se reactive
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
        layoutProductos.removeAllViews();

        try {
            JSONArray jsonArray = new JSONArray(data);
            if (jsonArray.length() == 0) {
                runOnUiThread(() -> Toast.makeText(this, "No hay productos disponibles", Toast.LENGTH_SHORT).show());
                return;
            }

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject producto = jsonArray.getJSONObject(i);

                String nombre = producto.getString("nombre");
                String descripcion = producto.getString("descripcion");
                int stock = producto.getInt("stock");
                double precio = producto.getDouble("precio");
                String imagenUrl = producto.getString("imagen");
                int id = producto.getInt("id");

                CardView cardView = new CardView(this);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                cardParams.setMargins(24, 16, 24, 16);
                cardView.setLayoutParams(cardParams);
                cardView.setCardElevation(8f);
                cardView.setRadius(16f);
                cardView.setCardBackgroundColor(0xFFFFFFFF);

                LinearLayout itemLayout = new LinearLayout(this);
                itemLayout.setOrientation(LinearLayout.VERTICAL);
                itemLayout.setPadding(24, 24, 24, 24);

                AppCompatTextView tvNombre = new AppCompatTextView(this);
                tvNombre.setText(nombre);
                tvNombre.setTextSize(20);
                tvNombre.setTextColor(0xFF1A1A1A);
                tvNombre.setTypeface(null, android.graphics.Typeface.BOLD);

                AppCompatTextView tvDesc = new AppCompatTextView(this);
                tvDesc.setText(descripcion);
                tvDesc.setTextSize(14);
                tvDesc.setTextColor(0xFF666666);
                LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                descParams.setMargins(0, 8, 0, 16);
                tvDesc.setLayoutParams(descParams);

                ImageView imageView = new ImageView(this);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 300);
                imgParams.setMargins(0, 0, 0, 16);
                imageView.setLayoutParams(imgParams);
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageView.setImageResource(android.R.drawable.progress_indeterminate_horizontal);

                new Thread(() -> {
                    try {
                        URL imgURL = new URL(imagenUrl);
                        HttpURLConnection imgConn = (HttpURLConnection) imgURL.openConnection();
                        imgConn.setConnectTimeout(5000);
                        imgConn.setReadTimeout(5000);
                        imgConn.setRequestMethod("GET");

                        InputStream input = imgConn.getInputStream();
                        Bitmap bitmap = BitmapFactory.decodeStream(input);

                        runOnUiThread(() -> imageView.setImageBitmap(bitmap));
                        input.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            imageView.setImageResource(android.R.drawable.stat_notify_error);
                            Toast.makeText(Catalogo2.this, "Error al cargar la imagen: " + nombre, Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();

                Button btnAgregar = new Button(this);
                btnAgregar.setText("Agregar al Carrito");
                btnAgregar.setBackgroundColor(0xFF6200EA);
                btnAgregar.setTextColor(0xFFFFFFFF);
                btnAgregar.setTextSize(16);
                btnAgregar.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                btnAgregar.setLayoutParams(btnParams);
                btnAgregar.setOnClickListener(v -> mostrarDialogoCantidad(id, nombre, stock));

                LinearLayout layoutInfo = new LinearLayout(this);
                layoutInfo.setOrientation(LinearLayout.HORIZONTAL);
                layoutInfo.setWeightSum(2);
                LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                infoParams.setMargins(0, 0, 0, 20);
                layoutInfo.setLayoutParams(infoParams);

                AppCompatTextView tvStock = new AppCompatTextView(this);
                tvStock.setText("Stock: " + stock);
                tvStock.setTextSize(16);
                tvStock.setTextColor(stock > 0 ? 0xFF4CAF50 : 0xFFF44336);
                tvStock.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams stockParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
                tvStock.setLayoutParams(stockParams);

                AppCompatTextView tvPrecio = new AppCompatTextView(this);
                tvPrecio.setText("$" + precio);
                tvPrecio.setTextSize(18);
                tvPrecio.setTextColor(0xFF2E7D32);
                tvPrecio.setTypeface(null, android.graphics.Typeface.BOLD);
                tvPrecio.setGravity(Gravity.END);
                LinearLayout.LayoutParams precioParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
                tvPrecio.setLayoutParams(precioParams);

                layoutInfo.addView(tvStock);
                layoutInfo.addView(tvPrecio);

                itemLayout.addView(tvNombre);
                itemLayout.addView(tvDesc);
                itemLayout.addView(imageView);
                itemLayout.addView(layoutInfo);
                itemLayout.addView(btnAgregar);

                cardView.addView(itemLayout);
                layoutProductos.addView(cardView);
            }
        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() -> Toast.makeText(this, "Error al procesar productos", Toast.LENGTH_SHORT).show());
        }
    }

    private void mostrarDialogoCantidad(int idProducto, String nombreProducto, int stockDisponible) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Agregar al Carrito");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText("1");
        builder.setView(input);

        builder.setPositiveButton("Agregar", (dialog, which) -> {
            String cantidadStr = input.getText().toString();
            if (cantidadStr.isEmpty()) {
                Toast.makeText(this, "Ingrese una cantidad válida", Toast.LENGTH_SHORT).show();
                return;
            }

            int cantidad = Integer.parseInt(cantidadStr);
            if (cantidad <= 0 || cantidad > stockDisponible) {
                Toast.makeText(this, "Cantidad no válida", Toast.LENGTH_SHORT).show();
                return;
            }

            agregarAlCarrito(idProducto, cantidad, stockDisponible);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private void agregarAlCarrito(int idProducto, int cantidad, int stockDisponible) {
        new Thread(() -> {
            try {
                String IP = "192.168.1.9";
                URL url = new URL("http://" + IP + "/Abarr/agregar_al_carrito_usuario.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);

                String postData = "id_producto=" + idProducto + "&cantidad=" + cantidad + "&id_usuario=" + idUsuario;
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
                                Toast.makeText(this, "Producto agregado al carrito", Toast.LENGTH_SHORT).show();
                                cargarProductos(); // Recargar productos para reflejar el stock actualizado
                            } else {
                                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error al procesar la respuesta del servidor", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error al agregar al carrito", Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}