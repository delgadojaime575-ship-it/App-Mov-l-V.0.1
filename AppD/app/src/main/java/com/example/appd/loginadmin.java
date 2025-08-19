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

import java.io.BufferedWriter;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class loginadmin extends AppCompatActivity {

    private EditText etEmailLogin, etPasswordLogin;
    private Button btnIniciarSesion, btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loginadmin);

        etEmailLogin = findViewById(R.id.etCorreoLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        btnVolver = findViewById(R.id.btnVolver);

        // Configurar el botón Volver
        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(loginadmin.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        // Configurar el botón Iniciar Sesión
        btnIniciarSesion.setOnClickListener(v -> {
            String email = etEmailLogin.getText().toString().trim();
            String password = etPasswordLogin.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            new LoginTask().execute(email, password);
        });
    }

    private class LoginTask extends AsyncTask<String, Void, Boolean> {
        @Override
        protected Boolean doInBackground(String... params) {
            String email = params[0];
            String password = params[1];

            try {
                // ✅ Usa tu IP local (la de tu PC, en la misma red Wi-Fi)
                URL url = new URL("http://192.168.1.9/Abarr/login2.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setConnectTimeout(5000);

                // ✅ Enviar como 'email' (como espera tu PHP)
                String postData = "email=" + URLEncoder.encode(email, "UTF-8") +
                        "&password=" + URLEncoder.encode(password, "UTF-8");

                // ✅ Esencial: Indicar el tipo de contenido
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

                OutputStream os = conn.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, "UTF-8"));
                writer.write(postData);
                writer.flush();
                writer.close();
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    StringBuilder sb = new StringBuilder();
                    try (java.util.Scanner s = new java.util.Scanner(conn.getInputStream())) {
                        while (s.hasNext()) {
                            sb.append(s.nextLine());
                        }
                    }
                    JSONObject response = new JSONObject(sb.toString());
                    return response.getBoolean("success");
                } else {
                    return false;
                }
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(loginadmin.this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(loginadmin.this, AdminActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(loginadmin.this, "Credenciales incorrectas", Toast.LENGTH_SHORT).show();
            }
        }
    }
}