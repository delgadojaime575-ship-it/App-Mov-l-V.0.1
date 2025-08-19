package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AddUserActivity extends AppCompatActivity {

    private static final String REGISTER_URL = "http://192.168.1.9/Abarr/register2.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_user);

        // Inicializar vistas
        EditText etNombre = findViewById(R.id.etNombre);
        EditText etApellidos = findViewById(R.id.etApellidos);
        EditText etTelefono = findViewById(R.id.etTelefono);
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etUsuario = findViewById(R.id.etUsuario); // Campo añadido
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);

        // Configurar evento de clic para registrar
        btnRegistrar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String apellidos = etApellidos.getText().toString().trim();
            String telefono = etTelefono.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String usuario = etUsuario.getText().toString().trim(); // Campo añadido
            String password = etPassword.getText().toString().trim();

            // Validaciones
            if (nombre.isEmpty() || apellidos.isEmpty() || telefono.isEmpty() ||
                    email.isEmpty() || password.isEmpty() || usuario.isEmpty()) { // Validación añadida
                Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!isValidEmail(email)) {
                Toast.makeText(this, "Correo electrónico no válido", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear objeto JSON con los datos
            JSONObject userData = new JSONObject();
            try {
                userData.put("nombre", nombre);
                userData.put("apellidos", apellidos);
                userData.put("telefono", telefono);
                userData.put("email", email);
                userData.put("password", password);
                userData.put("usuario", usuario); // Campo añadido
            } catch (Exception e) {
                Toast.makeText(this, "Error al formatear datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            // Enviar datos al servidor
            new RegisterTask().execute(userData.toString());
        });
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    // Clase interna estática para manejar la solicitud HTTP POST
    private class RegisterTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String jsonData = params[0];
            HttpURLConnection conn = null;
            try {
                URL url = new URL(REGISTER_URL);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);

                // Enviar datos
                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonData.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Leer respuesta
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    return "Registro exitoso";
                } else {
                    return "Error al registrar: Código " + responseCode;
                }
            } catch (Exception e) {
                e.printStackTrace();
                return "Error de red: " + e.getMessage();
            } finally {
                if (conn != null) {
                    conn.disconnect(); // Cerrar conexión explícitamente
                }
            }
        }

        @Override
        protected void onPostExecute(String result) {
            // Mostrar resultado al usuario
            Toast.makeText(AddUserActivity.this, result, Toast.LENGTH_SHORT).show();

            // Verificar si el registro fue exitoso
            if ("Registro exitoso".equals(result)) {
                // Limpiar campos
                ((EditText) findViewById(R.id.etNombre)).setText("");
                ((EditText) findViewById(R.id.etApellidos)).setText("");
                ((EditText) findViewById(R.id.etTelefono)).setText("");
                ((EditText) findViewById(R.id.etEmail)).setText("");
                ((EditText) findViewById(R.id.etUsuario)).setText(""); // Limpiar usuario
                ((EditText) findViewById(R.id.etPassword)).setText("");

                // Redirigir a MainActivity
                startActivity(new Intent(AddUserActivity.this, AddUserActivity.class));
                finish();
            }
        }
    }
}