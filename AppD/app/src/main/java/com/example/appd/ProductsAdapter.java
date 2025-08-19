package com.example.appd;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductViewHolder> {

    private ArrayList<Product> productList;

    public interface OnItemClickListener {
        void onItemClick(Product product);
    }

    private final OnItemClickListener listener;

    public ProductsAdapter(ArrayList<Product> productList, OnItemClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvNombre.setText(product.getNombre());
        holder.tvDescripcion.setText(product.getDescripcion());
        holder.tvStock.setText("Stock: " + product.getStock());
        holder.tvPrecio.setText("$" + product.getPrecio());

        // Cargar la imagen manualmente
        try {
            new Thread(() -> {
                try {
                    URL url = new URL(product.getImagen());
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();
                    InputStream input = connection.getInputStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(input);

                    // Actualizar la vista de la imagen en el hilo principal
                    holder.itemView.post(() -> holder.ivImagen.setImageBitmap(bitmap));
                } catch (Exception e) {
                    e.printStackTrace();
                    holder.itemView.post(() -> holder.ivImagen.setImageResource(android.R.drawable.ic_menu_gallery)); // Imagen de relleno
                }
            }).start();
        } catch (Exception e) {
            e.printStackTrace();
            holder.ivImagen.setImageResource(android.R.drawable.ic_menu_gallery); // Imagen de relleno
        }

        // Manejar el clic en el elemento
        holder.itemView.setOnClickListener(v -> listener.onItemClick(product));
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDescripcion, tvStock, tvPrecio;
        ImageView ivImagen;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvDescripcion = itemView.findViewById(R.id.tv_descripcion);
            tvStock = itemView.findViewById(R.id.tv_stock);
            tvPrecio = itemView.findViewById(R.id.tv_precio);
            ivImagen = itemView.findViewById(R.id.iv_imagen);
        }
    }
}