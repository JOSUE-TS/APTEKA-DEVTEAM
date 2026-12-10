package pe.apteka.modelo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class IncidenciaFormulario {
    @NotBlank(message = "Selecciona si se trata de una devolución o una incidencia.")
    private String tipo;
    private Long pedidoId;
    @NotNull(message = "Selecciona el lote relacionado.")
    @Positive(message = "Selecciona un lote válido.")
    private Long loteId;
    @Positive(message = "La cantidad debe ser mayor que cero.")
    private int cantidad = 1;
    @NotBlank(message = "Describe la devolución o incidencia.")
    @Size(max = 500, message = "La descripción admite hasta 500 caracteres.")
    private String descripcion;

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }
    public Long getLoteId() { return loteId; }
    public void setLoteId(Long loteId) { this.loteId = loteId; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
}
