package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedWriter;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class LoginActivity extends AppCompatActivity {

    EditText etCorreo, etPassword;
    Button btnLogin, tvRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Enlazar vistas
        etCorreo = findViewById(R.id.etCorreoLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnIniciarSesion);
        tvRegistro = findViewById(R.id.tvRegister);

        // Botón "Admin"
        Button btnAdmin = findViewById(R.id.btnOtroLogin);
        btnAdmin.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, loginadmin.class);
            startActivity(intent);
        });

        // Botón Iniciar Sesión
        btnLogin.setOnClickListener(v -> {
            String correo = etCorreo.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (correo.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            new LoginTask().execute(correo, password);
        });

        // Botón Registrarse
        tvRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroActivity.class);
            startActivity(intent);
        });
    }

    private class LoginTask extends AsyncTask<String, Void, JSONObject> {
        @Override
        protected JSONObject doInBackground(String... params) {
            try {
                // URL del endpoint
                URL url = new URL("http://192.168.1.9/Abarr/login.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000); // 10 segundos
                conn.setReadTimeout(10000);    // 10 segundos

                // Construir los datos POST
                String postData = "correo=" + URLEncoder.encode(params[0], "UTF-8") +
                        "&password=" + URLEncoder.encode(params[1], "UTF-8");

                Log.d("LoginRequest", "URL: http://192.168.1.9/Abarr/login.php");
                Log.d("LoginRequest", "Correo: " + params[0]);
                Log.d("LoginRequest", "Password: " + params[1]);
                Log.d("LoginRequest", "PostData: " + postData);

                // Enviar los datos
                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(postData);
                writer.flush();
                writer.close();
                os.close();

                // Leer la respuesta
                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    StringBuilder sb = new StringBuilder();
                    try (java.util.Scanner s = new java.util.Scanner(conn.getInputStream())) {
                        while (s.hasNext()) {
                            sb.append(s.nextLine());
                        }
                    }
                    Log.d("LoginResponse", sb.toString()); // Depuración: Imprimir la respuesta
                    return new JSONObject(sb.toString());
                } else {
                    Log.e("LoginError", "Código de respuesta: " + responseCode);
                    return null;
                }
            } catch (Exception e) {
                e.printStackTrace();
                Log.e("LoginError", "Error: " + e.getMessage());
                return null;
            }
        }

        @Override
        protected void onPostExecute(JSONObject response) {
            if (response != null) {
                try {
                    boolean success = response.getBoolean("success");
                    if (success) {
                        int idUsuario = response.getInt("id_usuario");
                        String nombre = response.getString("nombre");
                        String apellidos = response.getString("apellidos");
                        String direccion = response.getString("direccion"); // Usar "direccion" como se define en el JSON
                        String telefono = response.getString("telefono");
                        String correo = response.getString("correo");

                        // Pasar datos a Catalogo2
                        Intent intent = new Intent(LoginActivity.this, Catalogo2.class);
                        intent.putExtra("id_usuario", idUsuario);
                        intent.putExtra("nombre", nombre);
                        intent.putExtra("apellidos", apellidos);
                        intent.putExtra("direccion", direccion);
                        intent.putExtra("telefono", telefono);
                        intent.putExtra("correo", correo);
                        startActivity(intent);
                        finish(); // Cerrar LoginActivity
                    } else {
                        String error = response.getString("error");
                        Toast.makeText(LoginActivity.this, error, Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(LoginActivity.this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(LoginActivity.this, "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        }
    }
}