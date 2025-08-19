package com.example.appd;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class Catalogo extends Activity {

    private String URL_PHP;
    private Button btnVolver;
    private LinearLayout layoutProductos;
    private EditText editTextBuscar;

    // Listas para manejar productos y búsquedas
    private final ArrayList<LinearLayout> listaProductos = new ArrayList<>();
    private final ArrayList<String> nombresProductos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        // Detectar si es emulador o dispositivo real
        String IP;
        if (android.os.Build.FINGERPRINT.contains("generic") ||
                android.os.Build.MODEL.contains("google_sdk") ||
                android.os.Build.MODEL.contains("Emulator")) {
            IP = "10.0.2.2"; // Emulador
        } else {
            IP = "192.168.1.9"; // Dispositivo real
        }

        URL_PHP = "http://" + IP + "/Abarr/catalogo.php";

        // Enlazar vistas
        btnVolver = findViewById(R.id.btnVolver);
        layoutProductos = findViewById(R.id.layoutProductos);
        editTextBuscar = findViewById(R.id.editTextBuscar);

        // ⚠️ Permitir red en hilo principal (SOLO para pruebas)
        android.os.StrictMode.setThreadPolicy(
                new android.os.StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

        // Cargar productos
        cargarProductos();

        // 🔍 Buscador en tiempo real
        editTextBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim().toLowerCase();
                filtrarProductos(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Botón volver
        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarProductos() {
        try {
            URL url = new URL(URL_PHP);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            InputStream inputStream = conn.getInputStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line).append("\n");
            }
            reader.close();
            inputStream.close();

            // Procesar cada línea (nombre|descripcion|stock|precio|imagen_url)
            String[] lines = result.toString().split("\n");
            for (String producto : lines) {
                producto = producto.trim();
                if (producto.isEmpty()) continue;

                String[] datos = producto.split("\\|");
                if (datos.length < 5) continue;

                String nombre = datos[0];
                String descripcion = datos[1];
                String stock = datos[2];
                String precio = datos[3];
                String imagenUrl = datos[4];

                // Guardar nombre en minúsculas para búsqueda
                nombresProductos.add(nombre.toLowerCase());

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
                androidx.appcompat.widget.AppCompatTextView tvNombre = new androidx.appcompat.widget.AppCompatTextView(this);
                tvNombre.setText("Nombre: " + nombre);
                tvNombre.setTextAppearance(android.R.style.TextAppearance_Medium);
                tvNombre.setPadding(16, 16, 16, 8);

                // Descripción
                androidx.appcompat.widget.AppCompatTextView tvDesc = new androidx.appcompat.widget.AppCompatTextView(this);
                tvDesc.setText("Descripción: " + descripcion);
                tvDesc.setPadding(16, 0, 16, 8);

                // Stock
                androidx.appcompat.widget.AppCompatTextView tvStock = new androidx.appcompat.widget.AppCompatTextView(this);
                tvStock.setText("Stock: " + stock);
                tvStock.setPadding(16, 0, 16, 8);

                // Precio
                androidx.appcompat.widget.AppCompatTextView tvPrecio = new androidx.appcompat.widget.AppCompatTextView(this);
                tvPrecio.setText("Precio: $" + precio);
                tvPrecio.setPadding(16, 0, 16, 8);

                // Imagen
                ImageView imagen = new ImageView(this);
                imagen.setLayoutParams(new LinearLayout.LayoutParams(400, 400));
                imagen.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imagen.setImageResource(android.R.drawable.progress_indeterminate_horizontal);

                // Añadir vistas al layout
                itemLayout.addView(tvNombre);
                itemLayout.addView(tvDesc);
                itemLayout.addView(tvStock);
                itemLayout.addView(tvPrecio);
                itemLayout.addView(imagen);

                // Guardar en listas
                listaProductos.add(itemLayout);

                // Mostrar inicialmente
                layoutProductos.addView(itemLayout);

                // Cargar imagen en hilo secundario
                new Thread(() -> {
                    try {
                        URL imgURL = new URL(imagenUrl);
                        HttpURLConnection imgConn = (HttpURLConnection) imgURL.openConnection();
                        imgConn.setConnectTimeout(5000);
                        imgConn.setReadTimeout(5000);
                        imgConn.setRequestMethod("GET");

                        InputStream input = imgConn.getInputStream();
                        Bitmap bitmap = BitmapFactory.decodeStream(input);

                        runOnUiThread(() -> imagen.setImageBitmap(bitmap));
                        input.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        runOnUiThread(() -> {
                            imagen.setImageResource(android.R.drawable.stat_notify_error);
                            Toast.makeText(Catalogo.this, "Error imagen: " + nombre, Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    // Método para filtrar productos por nombre
    private void filtrarProductos(String query) {
        layoutProductos.removeAllViews(); // Limpiar vista

        if (query.isEmpty()) {
            // Mostrar todos
            for (LinearLayout item : listaProductos) {
                layoutProductos.addView(item);
            }
            return;
        }

        boolean encontrado = false;
        for (int i = 0; i < listaProductos.size(); i++) {
            if (nombresProductos.get(i).contains(query)) {
                layoutProductos.addView(listaProductos.get(i));
                encontrado = true;
            }
        }

        // Mensaje si no hay coincidencias
        if (!encontrado) {
            androidx.appcompat.widget.AppCompatTextView tvEmpty = new androidx.appcompat.widget.AppCompatTextView(this);
            tvEmpty.setText("No se encontraron productos");
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setTextSize(16);
            tvEmpty.setTextColor(Color.GRAY);
            tvEmpty.setPadding(32, 32, 32, 32);
            layoutProductos.addView(tvEmpty);
        }
    }
}