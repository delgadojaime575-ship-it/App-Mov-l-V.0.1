package com.example.appd;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // Referencias a los botones
        Button btnAddUser = findViewById(R.id.btnAddUser);
        Button btnAddProduct = findViewById(R.id.btnAddProduct);
        Button btnEditProduct = findViewById(R.id.btnEditProduct);
        Button btnDeleteProduct = findViewById(R.id.btnDeleteProduct);
        Button btnDeleteProductNew = findViewById(R.id.btnDeleteProductNew); // Nuevo botón

        // Listener para Agregar Nuevo Usuario
        btnAddUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, AddUserActivity.class);
                startActivity(intent);
            }
        });

        // Listener para Agregar Nuevo Producto
        btnAddProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, MainActivity2.class);
                startActivity(intent);
            }
        });

        // Listener para Editar Productos
        btnEditProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, ProductsListActivity.class);
                startActivity(intent);
            }
        });

        // Listener para Volver
        btnDeleteProduct.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, loginadmin.class);
                startActivity(intent);
            }
        });

        // Listener para Eliminar Producto (Nuevo)
        btnDeleteProductNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, DeleteProductActivity.class);
                startActivity(intent);
            }
        });
    }
}