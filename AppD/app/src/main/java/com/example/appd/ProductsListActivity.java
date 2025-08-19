package com.example.appd;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ProductsListActivity extends AppCompatActivity {

    private RecyclerView recyclerViewProducts;
    private ArrayList<Product> productList = new ArrayList<>();
    private ProductsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products_list);

        // Configurar RecyclerView
        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));

        // Configurar el adaptador
        adapter = new ProductsAdapter(productList, product -> {
            // Redirigir a EditProductActivity cuando se selecciona un producto
            Intent intent = new Intent(ProductsListActivity.this, EditProductActivity.class);
            intent.putExtra("nombre", product.getNombre());
            intent.putExtra("descripcion", product.getDescripcion());
            intent.putExtra("stock", String.valueOf(product.getStock()));
            intent.putExtra("precio", String.valueOf(product.getPrecio()));
            intent.putExtra("codigo", product.getCodigo());
            intent.putExtra("imagen", product.getImagen()); // Pasar la URL de la imagen
            startActivity(intent);
        });
        recyclerViewProducts.setAdapter(adapter);

        // Cargar productos desde el servidor
        new FetchProductsTask().execute();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar la lista de productos cada vez que la actividad se vuelva visible
        new FetchProductsTask().execute();
    }

    // Tarea asíncrona para obtener la lista de productos
    private class FetchProductsTask extends AsyncTask<Void, Void, String> {

        @Override
        protected String doInBackground(Void... voids) {
            try {
                String IP = "192.168.1.9"; // Cambia esto si es necesario
                URL url = new URL("http://" + IP + "/Abarr/get_products.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine).append("\n");
                }
                in.close();

                return response.toString();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result == null) {
                System.out.println("Error: No se pudo conectar al servidor.");
                return;
            }

            // Limpiar la lista antes de agregar nuevos productos
            productList.clear();

            // Procesar cada línea (nombre|descripcion|stock|precio|codigo|imagen_url)
            String[] lines = result.split("\n");
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty() || !line.contains("|")) continue;

                String[] datos = line.split("\\|");
                if (datos.length < 6) {
                    System.out.println("Datos incompletos: " + line);
                    continue; // Saltar líneas incompletas
                }

                try {
                    String nombre = datos[0];
                    String descripcion = datos[1];
                    int stock = Integer.parseInt(datos[2]);
                    double precio = Double.parseDouble(datos[3]);
                    String codigo = datos[4];
                    String imagen = datos[5];

                    // Agregar el producto a la lista
                    productList.add(new Product(nombre, descripcion, precio, stock, codigo, imagen));
                } catch (Exception e) {
                    System.out.println("Error al procesar la línea: " + line);
                    e.printStackTrace();
                }
            }

            // Notificar al adaptador que los datos han cambiado
            adapter.notifyDataSetChanged();
        }
    }
}