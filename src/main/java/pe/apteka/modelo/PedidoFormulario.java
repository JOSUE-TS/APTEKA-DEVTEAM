package pe.apteka.modelo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class PedidoFormulario {
    @NotNull(message = "Selecciona un cliente.")
    @Positive(message = "Selecciona un cliente válido.")
    private Long clienteId;
    @Size(max = 300, message = "La observación admite hasta 300 caracteres.")
    private String observacion;
    @Valid
    @NotEmpty(message = "Agrega al menos un producto al pedido.")
    private List<DetallePedidoFormulario> detalles = new ArrayList<>(List.of(new DetallePedidoFormulario()));

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public List<DetallePedidoFormulario> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedidoFormulario> detalles) { this.detalles = detalles; }
}
