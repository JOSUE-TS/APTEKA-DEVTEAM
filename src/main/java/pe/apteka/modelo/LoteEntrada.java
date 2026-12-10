package pe.apteka.modelo;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class LoteEntrada {
    @NotNull(message = "Selecciona un producto.")
    @Positive(message = "Selecciona un producto válido.")
    private Long productoId;
    @NotNull(message = "Selecciona un proveedor.")
    @Positive(message = "Selecciona un proveedor válido.")
    private Long proveedorId;
    @NotBlank(message = "Ingresa el código del lote.")
    @Size(max = 60, message = "El código del lote admite hasta 60 caracteres.")
    private String codigoLote;
    @NotNull(message = "Ingresa la fecha de vencimiento.")
    @FutureOrPresent(message = "La fecha de vencimiento no puede estar en el pasado.")
    private LocalDate fechaVencimiento;
    @Min(value = 1, message = "La cantidad ingresada debe ser mayor que cero.")
    private int cantidad;
    @Size(max = 300, message = "La observación admite hasta 300 caracteres.")
    private String observacion;

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public Long getProveedorId() { return proveedorId; }
    public void setProveedorId(Long proveedorId) { this.proveedorId = proveedorId; }
    public String getCodigoLote() { return codigoLote; }
    public void setCodigoLote(String codigoLote) { this.codigoLote = codigoLote; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
