package com.example.appd;

public class Product {
    private String nombre;
    private String descripcion;
    private double precio;
    private int stock;
    private String codigo;
    private String imagen;

    public Product(String nombre, String descripcion, double precio, int stock, String codigo, String imagen) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.codigo = codigo;
        this.imagen = imagen;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getStock() {
        return stock;
    }

    public double getPrecio() {
        return precio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getImagen() {
        return imagen;
    }
}