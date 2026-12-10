package pe.apteka.acceso;

import pe.apteka.modelo.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface FlujoDAO {
    List<LoteInventario> listarLotes();
    long stockDisponible(long productoId);
    boolean productoActivo(long id);
    boolean proveedorActivo(long id);
    boolean clienteActivo(long id);
    Optional<BigDecimal> precioProductoActivo(long id);
    long registrarLote(LoteEntrada entrada, String usuario);
    List<PedidoResumen> listarPedidos();
    long guardarPedido(long clienteId, BigDecimal total, String observacion, String usuario);
    void guardarDetallePedido(long pedidoId, long productoId, int cantidad, BigDecimal precio, BigDecimal subtotal);
    Optional<String> estadoPedido(long id);
    Map<Long, Integer> detallesPedido(long id);
    List<LoteStock> bloquearLotesDisponibles(long productoId);
    void disminuirStock(long loteId, int cantidad);
    void registrarAsignacionLote(long pedidoId, long loteId, long productoId, int cantidad);
    void registrarMovimiento(long loteId, String tipo, int cantidad, String referencia, String observacion, String usuario);
    boolean marcarPreparado(long id);
    boolean marcarDespachado(long id);
    boolean cancelarPedido(long id);
    List<IncidenciaResumen> listarIncidencias();
    java.util.Optional<IncidenciaResumen> buscarIncidencia(long id);
    long guardarIncidencia(IncidenciaFormulario formulario, String usuario);
    boolean devolucionValida(long pedidoId, long loteId, int cantidad);
    Optional<LoteStock> bloquearLote(long id);
    boolean resolverIncidencia(long id, String estado, String usuario);
    void aumentarStock(long loteId, int cantidad);
    Map<String, Long> resumenDashboard();
    List<LoteInventario> lotesPorVencer(int dias);
    List<AlertaStock> productosBajoMinimo();
    List<Map<String, Object>> movimientosRecientes(int limite);
}
