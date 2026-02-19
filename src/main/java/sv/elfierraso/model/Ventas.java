package sv.elfierraso.model;

import java.time.LocalDate;

public class Ventas {

    private int id;
    private String producto;
    private int cantidad;
    private double total;
    private LocalDate fecha;

    public Ventas() {
    }

    public Ventas(int id, String producto, int cantidad, double total, LocalDate fecha) {
        this.id = id;
        this.producto = producto;
        this.cantidad = cantidad;
        this.total = total;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}
