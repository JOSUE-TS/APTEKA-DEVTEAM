package pe.apteka.modelo;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Producto {
    private String categoria = "Sin categoría";
    private String tipoImagen;

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getTipoImagen() { return tipoImagen; }
    public void setTipoImagen(String tipoImagen) { this.tipoImagen = tipoImagen; }
    private Long id;
    @NotBlank(message = "Ingresa el código del producto.")
    @Size(max = 30, message = "El código admite hasta 30 caracteres.")
    private String codigo;
    @NotBlank(message = "Ingresa el nombre del producto.")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres.")
    private String nombre;
    @Size(max = 500, message = "La descripción admite hasta 500 caracteres.")
    private String descripcion;
    @Size(max = 80, message = "La marca admite hasta 80 caracteres.")
    private String marca;
    @Size(max = 80, message = "La presentación admite hasta 80 caracteres.")
    private String presentacion;
    @NotNull(message = "Ingresa el precio del producto.")
    @DecimalMin(value = "0.00", message = "El precio debe ser igual o mayor que cero.")
    @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 enteros y 2 decimales.")
    private BigDecimal precio;
    @Min(value = 0, message = "El stock mínimo no puede ser negativo.")
    private int stockMinimo;
    private boolean activo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
