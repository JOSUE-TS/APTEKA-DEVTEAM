package pe.apteka.modelo;

import java.time.LocalDate;

public class LoteInventario {
    private Long id;
    private String productoCodigo;
    private String productoNombre;
    private String proveedorNombre;
    private String codigoLote;
    private LocalDate fechaVencimiento;
    private int cantidadIngresada;
    private int stockActual;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProductoCodigo() { return productoCodigo; }
    public void setProductoCodigo(String productoCodigo) { this.productoCodigo = productoCodigo; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getProveedorNombre() { return proveedorNombre; }
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getCantidadIngresada() { return cantidadIngresada; }
    public void setCantidadIngresada(int cantidadIngresada) { this.cantidadIngresada = cantidadIngresada; }
    public int getStockActual() { return stockActual; }
    public void setStockActual(int stockActual) { this.stockActual = stockActual; }
    public boolean isVencido() { return fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now()); }
}
