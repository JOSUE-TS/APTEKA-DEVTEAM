package pe.apteka.servicio;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.apteka.acceso.FlujoDAO;
import pe.apteka.modelo.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OperacionServicio {
    private final FlujoDAO flujoDAO;
    private final Validator validador;

    public OperacionServicio(FlujoDAO flujoDAO, Validator validador) {
        this.flujoDAO = flujoDAO;
        this.validador = validador;
    }

    public List<LoteInventario> listarLotes() { return flujoDAO.listarLotes(); }
    public long stockDisponible(long productoId) { return flujoDAO.stockDisponible(productoId); }
    public List<PedidoResumen> listarPedidos() { return flujoDAO.listarPedidos(); }
    public List<IncidenciaResumen> listarIncidencias() { return flujoDAO.listarIncidencias(); }
    public Map<String, Long> resumenDashboard() { return flujoDAO.resumenDashboard(); }
    public List<LoteInventario> lotesPorVencer(int dias) { return flujoDAO.lotesPorVencer(dias); }
    public List<AlertaStock> productosBajoMinimo() { return flujoDAO.productosBajoMinimo(); }
    public List<Map<String, Object>> movimientosRecientes(int limite) { return flujoDAO.movimientosRecientes(limite); }

    @Transactional
    public void registrarEntrada(LoteEntrada entrada, String usuario) {
        validar(entrada);
        if (!flujoDAO.productoActivo(entrada.getProductoId())) {
            throw new IllegalArgumentException("El producto no existe o está inactivo.");
        }
        if (!flujoDAO.proveedorActivo(entrada.getProveedorId())) {
            throw new IllegalArgumentException("El proveedor no existe o está inactivo.");
        }
        entrada.setCodigoLote(limpiar(entrada.getCodigoLote()));
        entrada.setObservacion(limpiar(entrada.getObservacion()));
        try {
            flujoDAO.registrarLote(entrada, usuario);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Ese código de lote ya está registrado para el producto seleccionado.");
        }
    }

    @Transactional
    public BigDecimal registrarPedido(PedidoFormulario formulario, String usuario) {
        validar(formulario);
        if (formulario.getDetalles().size() > 30) {
            throw new IllegalArgumentException("Un pedido admite hasta 30 líneas de productos.");
        }
        if (!flujoDAO.clienteActivo(formulario.getClienteId())) {
            throw new IllegalArgumentException("El cliente no existe o está inactivo.");
        }
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (DetallePedidoFormulario detalle : formulario.getDetalles()) {
            if (detalle == null || detalle.getProductoId() == null || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException("Completa el producto y la cantidad de cada línea.");
            }
            if (cantidades.putIfAbsent(detalle.getProductoId(), detalle.getCantidad()) != null) {
                throw new IllegalArgumentException("No repitas un producto en el pedido; ajusta su cantidad en una sola línea.");
            }
        }

        Map<Long, BigDecimal> precios = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> detalle : cantidades.entrySet()) {
            BigDecimal precio = flujoDAO.precioProductoActivo(detalle.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Uno de los productos no existe o está inactivo."));
            long disponible = flujoDAO.stockDisponible(detalle.getKey());
            if (disponible < detalle.getValue()) {
                throw new IllegalArgumentException("Stock insuficiente para el producto seleccionado. Disponible: " + disponible + ".");
            }
            precios.put(detalle.getKey(), precio);
            total = total.add(precio.multiply(BigDecimal.valueOf(detalle.getValue())));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);
        long pedidoId = flujoDAO.guardarPedido(formulario.getClienteId(), total, limpiar(formulario.getObservacion()), usuario);
        for (Map.Entry<Long, Integer> detalle : cantidades.entrySet()) {
            BigDecimal precio = precios.get(detalle.getKey());
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(detalle.getValue())).setScale(2, RoundingMode.HALF_UP);
            flujoDAO.guardarDetallePedido(pedidoId, detalle.getKey(), detalle.getValue(), precio, subtotal);
        }
        return total;
    }

    @Transactional
    public void prepararPedido(long id) {
        validarId(id);
        String estado = flujoDAO.estadoPedido(id).orElseThrow(() -> new IllegalArgumentException("No se encontró el pedido."));
        if (!"PENDIENTE".equals(estado)) throw new IllegalArgumentException("Solo se pueden preparar pedidos pendientes.");
        if (!flujoDAO.marcarPreparado(id)) throw new IllegalArgumentException("El pedido cambió de estado. Actualiza la página.");
    }

    @Transactional
    public void despacharPedido(long id, String usuario) {
        validarId(id);
        String estado = flujoDAO.estadoPedido(id).orElseThrow(() -> new IllegalArgumentException("No se encontró el pedido."));
        if (!"PREPARADO".equals(estado)) throw new IllegalArgumentException("El pedido debe estar preparado antes del despacho.");
        Map<Long, Integer> detalles = flujoDAO.detallesPedido(id);
        if (detalles.isEmpty()) throw new IllegalArgumentException("El pedido no contiene productos.");

        for (Map.Entry<Long, Integer> detalle : detalles.entrySet()) {
            int pendiente = detalle.getValue();
            List<LoteStock> lotes = flujoDAO.bloquearLotesDisponibles(detalle.getKey());
            for (LoteStock lote : lotes) {
                if (pendiente == 0) break;
                int cantidad = Math.min(pendiente, lote.getStockActual());
                flujoDAO.disminuirStock(lote.getId(), cantidad);
                flujoDAO.registrarAsignacionLote(id, lote.getId(), detalle.getKey(), cantidad);
                flujoDAO.registrarMovimiento(lote.getId(), "SALIDA", cantidad, "PEDIDO-" + id,
                        "Despacho de pedido", usuario);
                pendiente -= cantidad;
            }
            if (pendiente > 0) {
                throw new IllegalArgumentException("No hay stock vigente suficiente para completar el despacho. No se descontó ninguna unidad.");
            }
        }
        if (!flujoDAO.marcarDespachado(id)) {
            throw new IllegalArgumentException("No se pudo confirmar el despacho; la operación fue revertida.");
        }
    }

    @Transactional
    public void cancelarPedido(long id) {
        validarId(id);
        if (!flujoDAO.cancelarPedido(id)) {
            throw new IllegalArgumentException("Solo se pueden cancelar pedidos pendientes o preparados.");
        }
    }

    @Transactional
    public void registrarIncidencia(IncidenciaFormulario formulario, String usuario) {
        validar(formulario);
        formulario.setTipo(formulario.getTipo().trim().toUpperCase(java.util.Locale.ROOT));
        formulario.setDescripcion(limpiar(formulario.getDescripcion()));
        if (!List.of("DEVOLUCION", "INCIDENCIA").contains(formulario.getTipo())) {
            throw new IllegalArgumentException("Selecciona un tipo de registro válido.");
        }
        if (flujoDAO.bloquearLote(formulario.getLoteId()).isEmpty()) {
            throw new IllegalArgumentException("No se encontró el lote seleccionado.");
        }
        if ("DEVOLUCION".equals(formulario.getTipo())) {
            if (formulario.getPedidoId() == null || formulario.getPedidoId() <= 0) {
                throw new IllegalArgumentException("Vincula la devolución con un pedido despachado.");
            }
            if (!flujoDAO.devolucionValida(formulario.getPedidoId(), formulario.getLoteId(), formulario.getCantidad())) {
                throw new IllegalArgumentException("La cantidad excede las unidades despachadas de ese lote o no corresponde al pedido.");
            }
        } else {
            formulario.setPedidoId(null);
        }
        flujoDAO.guardarIncidencia(formulario, usuario);
    }

    @Transactional
    public void resolverIncidencia(long id, boolean aceptar, String usuario) {
        validarId(id);
        IncidenciaResumen incidencia = flujoDAO.buscarIncidencia(id)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el registro seleccionado."));
        if (!"REGISTRADA".equals(incidencia.getEstado())) {
            throw new IllegalArgumentException("Este registro ya fue resuelto.");
        }
        String estado = aceptar ? "ACEPTADA" : "RECHAZADA";
        if (aceptar && "DEVOLUCION".equals(incidencia.getTipo())) {
            if (incidencia.getPedidoId() == null
                    || !flujoDAO.devolucionValida(incidencia.getPedidoId(), incidencia.getLoteId(), 0)) {
                throw new IllegalArgumentException("La devolución ya no coincide con el despacho registrado.");
            }
            if (flujoDAO.bloquearLote(incidencia.getLoteId()).isEmpty()) {
                throw new IllegalArgumentException("El lote relacionado ya no existe.");
            }
            flujoDAO.aumentarStock(incidencia.getLoteId(), incidencia.getCantidad());
            flujoDAO.registrarMovimiento(incidencia.getLoteId(), "DEVOLUCION", incidencia.getCantidad(),
                    "INCIDENCIA-" + id, "Devolución aceptada", usuario);
        }
        if (!flujoDAO.resolverIncidencia(id, estado, usuario)) {
            throw new IllegalArgumentException("El registro cambió de estado y no pudo resolverse.");
        }
    }

    private <T> void validar(T formulario) {
        Set<ConstraintViolation<T>> errores = validador.validate(formulario);
        if (!errores.isEmpty()) throw new IllegalArgumentException(errores.iterator().next().getMessage());
    }

    private void validarId(long id) {
        if (id <= 0) throw new IllegalArgumentException("Selecciona un registro válido.");
    }

    private String limpiar(String valor) {
        if (valor == null) return null;
        String limpio = valor.trim().replaceAll("\\s+", " ");
        return limpio.isEmpty() ? null : limpio;
    }
}
