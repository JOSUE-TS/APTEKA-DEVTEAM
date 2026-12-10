package pe.apteka.modelo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class DetallePedidoFormulario {
    @NotNull(message = "Selecciona un producto para cada detalle del pedido.")
    @Positive(message = "Selecciona un producto válido.")
    private Long productoId;
    @Positive(message = "La cantidad solicitada debe ser mayor que cero.")
    private int cantidad = 1;

    public Long getProductoId() { return productoId; }
    public void setProductoId(Long productoId) { this.productoId = productoId; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
