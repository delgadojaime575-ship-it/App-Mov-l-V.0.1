package com.example.appd;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONException;
import org.json.JSONObject;
import android.graphics.BitmapFactory;

public class EditProductActivity extends AppCompatActivity {

    private EditText editNombre, editDescripcion, editStock, editPrecio;
    private TextView tvCodigo; // Mostrar el código en un TextView (no editable)
    private ImageView ivCurrentImage;
    private String currentImage; // URL de la imagen actual
    private Uri selectedImageUri; // Para almacenar la URI de la nueva imagen seleccionada
    private String productCode; // Código del producto a editar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_product);

        // Inicializar vistas
        tvCodigo = findViewById(R.id.tvCodigo); // TextView para el código
        editNombre = findViewById(R.id.editNombre);
        editDescripcion = findViewById(R.id.editDescripcion);
        editStock = findViewById(R.id.editStock);
        editPrecio = findViewById(R.id.editPrecio);
        ivCurrentImage = findViewById(R.id.ivCurrentImage);

        // Obtener los datos del producto enviado desde ProductsListActivity
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            productCode = extras.getString("codigo"); // Obtener el código del producto
            String nombre = extras.getString("nombre");
            String descripcion = extras.getString("descripcion");
            String stock = extras.getString("stock");
            String precio = extras.getString("precio");
            currentImage = extras.getString("imagen"); // Obtener la URL de la imagen actual

            // Mostrar el código en el TextView (no editable)
            tvCodigo.setText(productCode);

            // Mostrar los datos actuales
            editNombre.setText(nombre);
            editDescripcion.setText(descripcion);
            editStock.setText(stock);
            editPrecio.setText(precio);

            // Cargar la imagen actual
            new LoadImageTask(ivCurrentImage).execute(currentImage);
        }

        // Listener para el botón Guardar
        findViewById(R.id.btnGuardar).setOnClickListener(v -> {
            String nuevoNombre = editNombre.getText().toString();
            String nuevaDescripcion = editDescripcion.getText().toString();
            String nuevoStock = editStock.getText().toString();
            String nuevoPrecio = editPrecio.getText().toString();

            // Validar campos obligatorios
            if (nuevoNombre.isEmpty() || nuevaDescripcion.isEmpty() || nuevoStock.isEmpty() || nuevoPrecio.isEmpty()) {
                Toast.makeText(EditProductActivity.this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Actualizar el producto en el servidor
            new UpdateProductTask().execute(nuevoNombre, nuevaDescripcion, nuevoStock, nuevoPrecio, currentImage);
        });

        // Listener para el botón Cancelar
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish()); // Cerrar la actividad

        // Listener para seleccionar una nueva imagen
        findViewById(R.id.btnSelectImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1); // Código de solicitud para obtener la imagen
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData(); // Almacenar la URI de la imagen seleccionada
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                ivCurrentImage.setImageBitmap(bitmap); // Mostrar la imagen seleccionada
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al cargar la imagen.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // TAREA ASÍNCRONA PARA ACTUALIZAR EL PRODUCTO EN EL SERVIDOR
    private class UpdateProductTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            try {
                String nuevoNombre = params[0];
                String nuevaDescripcion = params[1];
                String nuevoStock = params[2];
                String nuevoPrecio = params[3];
                String imagenActual = params[4];

                // Crear la conexión HTTP
                URL url = new URL("http://192.168.1.9/Abarr/update_product.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=*****");

                // Construir los datos POST
                DataOutputStream os = new DataOutputStream(conn.getOutputStream());
                os.writeBytes("--*****\r\n");
                os.writeBytes("Content-Disposition: form-data; name=\"codigo\"\r\n\r\n" + productCode + "\r\n");
                os.writeBytes("--*****\r\n");
                os.writeBytes("Content-Disposition: form-data; name=\"nombre\"\r\n\r\n" + nuevoNombre + "\r\n");
                os.writeBytes("--*****\r\n");
                os.writeBytes("Content-Disposition: form-data; name=\"descripcion\"\r\n\r\n" + nuevaDescripcion + "\r\n");
                os.writeBytes("--*****\r\n");
                os.writeBytes("Content-Disposition: form-data; name=\"stock\"\r\n\r\n" + nuevoStock + "\r\n");
                os.writeBytes("--*****\r\n");
                os.writeBytes("Content-Disposition: form-data; name=\"precio\"\r\n\r\n" + nuevoPrecio + "\r\n");

                // Si hay una nueva imagen seleccionada, adjuntarla
                if (selectedImageUri != null) {
                    os.writeBytes("--*****\r\n");
                    os.writeBytes("Content-Disposition: form-data; name=\"imagen_nueva\"; filename=\"image.jpg\"\r\n");
                    os.writeBytes("Content-Type: image/jpeg\r\n\r\n");

                    InputStream imageStream = getContentResolver().openInputStream(selectedImageUri);
                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = imageStream.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    imageStream.close();
                    os.writeBytes("\r\n");
                } else {
                    // Incluir la imagen actual si no se seleccionó una nueva
                    os.writeBytes("--*****\r\n");
                    os.writeBytes("Content-Disposition: form-data; name=\"imagen\"\r\n\r\n" + imagenActual + "\r\n");
                }

                os.writeBytes("--*****--\r\n");
                os.flush();
                os.close();

                // Leer la respuesta del servidor
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                return response.toString();
            } catch (Exception e) {
                Log.e("UpdateProductTask", "Error al actualizar el producto", e);
                return null;
            }
        }

        @Override
        protected void onPostExecute(String jsonResponse) {
            if (jsonResponse == null) {
                Toast.makeText(EditProductActivity.this, "Error: No se pudo conectar al servidor.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                JSONObject jsonObject = new JSONObject(jsonResponse);
                String status = jsonObject.getString("status");
                String message = jsonObject.getString("message");

                if (status.equals("success")) {
                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();

                    // Enviar resultado de éxito a ProductsListActivity
                    setResult(RESULT_OK);
                    finish(); // Regresar a la pantalla anterior
                } else {
                    Toast.makeText(EditProductActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                Log.e("UpdateProductTask", "Respuesta JSON inválida", e);
                Toast.makeText(EditProductActivity.this, "Error: Respuesta JSON inválida.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Tarea asíncrona para cargar la imagen actual
    private static class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private ImageView imageView;

        public LoadImageTask(ImageView imageView) {
            this.imageView = imageView;
        }

        @Override
        protected Bitmap doInBackground(String... urls) {
            String url = urls[0];
            Bitmap bitmap = null;
            try {
                URL imageUrl = new URL(url);
                HttpURLConnection connection = (HttpURLConnection) imageUrl.openConnection();
                connection.setDoInput(true);
                connection.connect();
                InputStream input = connection.getInputStream();
                bitmap = BitmapFactory.decodeStream(input); // Usando BitmapFactory
            } catch (Exception e) {
                e.printStackTrace();
            }
            return bitmap;
        }

        @Override
        protected void onPostExecute(Bitmap bitmap) {
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_gallery); // Imagen de relleno
            }
        }
    }
}