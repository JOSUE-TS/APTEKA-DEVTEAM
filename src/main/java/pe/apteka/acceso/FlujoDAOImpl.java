package pe.apteka.acceso;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.apteka.modelo.*;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class FlujoDAOImpl implements FlujoDAO {
    private final JdbcTemplate jdbc;

    private static final RowMapper<LoteInventario> MAPEO_LOTE = (fila, numero) -> {
        LoteInventario lote = new LoteInventario();
        lote.setId(fila.getLong("id"));
        lote.setProductoCodigo(fila.getString("producto_codigo"));
        lote.setProductoNombre(fila.getString("producto_nombre"));
        lote.setProveedorNombre(fila.getString("proveedor_nombre"));
        lote.setCodigoLote(fila.getString("codigo_lote"));
        lote.setFechaVencimiento(fila.getDate("fecha_vencimiento").toLocalDate());
        lote.setCantidadIngresada(fila.getInt("cantidad_ingresada"));
        lote.setStockActual(fila.getInt("stock_actual"));
        return lote;
    };

    private static final RowMapper<PedidoResumen> MAPEO_PEDIDO = (fila, numero) -> {
        PedidoResumen pedido = new PedidoResumen();
        pedido.setId(fila.getLong("id"));
        pedido.setCliente(fila.getString("cliente"));
        pedido.setFechaRegistro(toLocalDateTime(fila.getTimestamp("fecha_registro")));
        pedido.setEstado(fila.getString("estado"));
        pedido.setTotal(fila.getBigDecimal("total"));
        pedido.setDetalle(fila.getString("detalle"));
        return pedido;
    };

    private static final RowMapper<IncidenciaResumen> MAPEO_INCIDENCIA = (fila, numero) -> {
        IncidenciaResumen incidencia = new IncidenciaResumen();
        incidencia.setId(fila.getLong("id"));
        long pedidoId = fila.getLong("pedido_id");
        incidencia.setPedidoId(fila.wasNull() ? null : pedidoId);
        incidencia.setLoteId(fila.getLong("lote_id"));
        incidencia.setTipo(fila.getString("tipo"));
        incidencia.setProducto(fila.getString("producto"));
        incidencia.setCodigoLote(fila.getString("codigo_lote"));
        incidencia.setCantidad(fila.getInt("cantidad"));
        incidencia.setDescripcion(fila.getString("descripcion"));
        incidencia.setEstado(fila.getString("estado"));
        incidencia.setFechaRegistro(toLocalDateTime(fila.getTimestamp("fecha_registro")));
        return incidencia;
    };

    public FlujoDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<LoteInventario> listarLotes() {
        return jdbc.query("""
                SELECT l.id, p.codigo AS producto_codigo, p.nombre AS producto_nombre,
                       pr.razon_social AS proveedor_nombre, l.codigo_lote, l.fecha_vencimiento,
                       l.cantidad_ingresada, l.stock_actual
                FROM lote l JOIN producto p ON p.id = l.producto_id
                JOIN proveedor pr ON pr.id = l.proveedor_id
                ORDER BY l.fecha_vencimiento, p.nombre
                """, MAPEO_LOTE);
    }

    @Override
    public long stockDisponible(long productoId) {
        Long stock = jdbc.queryForObject("""
                SELECT COALESCE(SUM(l.stock_actual), 0) FROM lote l
                JOIN producto p ON p.id = l.producto_id
                WHERE l.producto_id = ? AND p.activo = TRUE
                  AND l.fecha_vencimiento >= CURRENT_DATE AND l.stock_actual > 0
                """, Long.class, productoId);
        return stock == null ? 0 : stock;
    }

    @Override
    public boolean productoActivo(long id) {
        Integer cantidad = jdbc.queryForObject("SELECT COUNT(*) FROM producto WHERE id = ? AND activo = TRUE", Integer.class, id);
        return cantidad != null && cantidad > 0;
    }

    @Override
    public boolean proveedorActivo(long id) {
        return existeActivo("proveedor", id);
    }

    @Override
    public boolean clienteActivo(long id) {
        return existeActivo("cliente", id);
    }

    private boolean existeActivo(String tabla, long id) {
        Integer cantidad = jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla + " WHERE id = ? AND activo = TRUE", Integer.class, id);
        return cantidad != null && cantidad > 0;
    }

    @Override
    public Optional<BigDecimal> precioProductoActivo(long id) {
        List<BigDecimal> precios = jdbc.query("SELECT precio FROM producto WHERE id = ? AND activo = TRUE AND precio IS NOT NULL",
                (fila, numero) -> fila.getBigDecimal(1), id);
        return precios.stream().findFirst();
    }

    @Override
    public long registrarLote(LoteEntrada entrada, String usuario) {
        Long id = jdbc.queryForObject("""
                INSERT INTO lote (producto_id, proveedor_id, codigo_lote, fecha_vencimiento,
                                  cantidad_ingresada, stock_actual)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, entrada.getProductoId(), entrada.getProveedorId(),
                entrada.getCodigoLote(), entrada.getFechaVencimiento(), entrada.getCantidad(), entrada.getCantidad());
        if (id == null) throw new IllegalStateException("No se pudo recuperar el lote registrado.");
        registrarMovimiento(id, "ENTRADA", entrada.getCantidad(), "ENTRADA-" + id, entrada.getObservacion(), usuario);
        return id;
    }

    @Override
    public List<PedidoResumen> listarPedidos() {
        return jdbc.query("""
                SELECT pe.id, c.razon_social AS cliente, pe.fecha_registro, pe.estado, pe.total,
                       COALESCE(string_agg(p.nombre || ' × ' || dp.cantidad, ', ' ORDER BY p.nombre), '') AS detalle
                FROM pedido pe JOIN cliente c ON c.id = pe.cliente_id
                LEFT JOIN detalle_pedido dp ON dp.pedido_id = pe.id
                LEFT JOIN producto p ON p.id = dp.producto_id
                GROUP BY pe.id, c.razon_social
                ORDER BY pe.fecha_registro DESC
                """, MAPEO_PEDIDO);
    }

    @Override
    public long guardarPedido(long clienteId, BigDecimal total, String observacion, String usuario) {
        Long id = jdbc.queryForObject("""
                INSERT INTO pedido (cliente_id, total, observacion, registrado_por)
                VALUES (?, ?, ?, ?) RETURNING id
                """, Long.class, clienteId, total, observacion, usuario);
        if (id == null) throw new IllegalStateException("No se pudo recuperar el pedido registrado.");
        return id;
    }

    @Override
    public void guardarDetallePedido(long pedidoId, long productoId, int cantidad, BigDecimal precio, BigDecimal subtotal) {
        jdbc.update("INSERT INTO detalle_pedido (pedido_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)",
                pedidoId, productoId, cantidad, precio, subtotal);
    }

    @Override
    public Optional<String> estadoPedido(long id) {
        List<String> estados = jdbc.query("SELECT estado FROM pedido WHERE id = ?", (fila, numero) -> fila.getString(1), id);
        return estados.stream().findFirst();
    }

    @Override
    public Map<Long, Integer> detallesPedido(long id) {
        Map<Long, Integer> detalles = new LinkedHashMap<>();
        jdbc.query("SELECT producto_id, cantidad FROM detalle_pedido WHERE pedido_id = ? ORDER BY id", fila -> {
            detalles.put(fila.getLong("producto_id"), fila.getInt("cantidad"));
        }, id);
        return detalles;
    }

    @Override
    public List<LoteStock> bloquearLotesDisponibles(long productoId) {
        return jdbc.query("""
                SELECT id, stock_actual FROM lote
                WHERE producto_id = ? AND fecha_vencimiento >= CURRENT_DATE AND stock_actual > 0
                ORDER BY fecha_vencimiento, id FOR UPDATE
                """, (fila, numero) -> new LoteStock(fila.getLong("id"), fila.getInt("stock_actual")), productoId);
    }

    @Override
    public void disminuirStock(long loteId, int cantidad) {
        if (jdbc.update("UPDATE lote SET stock_actual = stock_actual - ? WHERE id = ? AND stock_actual >= ?",
                cantidad, loteId, cantidad) != 1) {
            throw new IllegalArgumentException("El stock del lote cambió. Actualiza el inventario e inténtalo otra vez.");
        }
    }

    @Override
    public void registrarAsignacionLote(long pedidoId, long loteId, long productoId, int cantidad) {
        jdbc.update("INSERT INTO pedido_lote (pedido_id, lote_id, producto_id, cantidad) VALUES (?, ?, ?, ?)",
                pedidoId, loteId, productoId, cantidad);
    }

    @Override
    public void registrarMovimiento(long loteId, String tipo, int cantidad, String referencia,
                                    String observacion, String usuario) {
        jdbc.update("""
                INSERT INTO movimiento_inventario (lote_id, tipo, cantidad, referencia, observacion, registrado_por)
                VALUES (?, ?, ?, ?, ?, ?)
                """, loteId, tipo, cantidad, referencia, observacion, usuario);
    }

    @Override
    public boolean marcarPreparado(long id) {
        return jdbc.update("UPDATE pedido SET estado = 'PREPARADO' WHERE id = ? AND estado = 'PENDIENTE'", id) == 1;
    }

    @Override
    public boolean marcarDespachado(long id) {
        return jdbc.update("UPDATE pedido SET estado = 'DESPACHADO', fecha_despacho = CURRENT_TIMESTAMP WHERE id = ? AND estado = 'PREPARADO'", id) == 1;
    }

    @Override
    public boolean cancelarPedido(long id) {
        return jdbc.update("UPDATE pedido SET estado = 'CANCELADO' WHERE id = ? AND estado IN ('PENDIENTE', 'PREPARADO')", id) == 1;
    }

    @Override
    public List<IncidenciaResumen> listarIncidencias() {
        return jdbc.query("""
                SELECT i.id, i.pedido_id, i.lote_id, i.tipo, p.nombre AS producto,
                       l.codigo_lote, i.cantidad, i.descripcion, i.estado, i.fecha_registro
                FROM incidencia i JOIN lote l ON l.id = i.lote_id
                JOIN producto p ON p.id = l.producto_id
                ORDER BY i.fecha_registro DESC
                """, MAPEO_INCIDENCIA);
    }

    @Override
    public Optional<IncidenciaResumen> buscarIncidencia(long id) {
        List<IncidenciaResumen> resultados = jdbc.query("""
                SELECT i.id, i.pedido_id, i.lote_id, i.tipo, p.nombre AS producto,
                       l.codigo_lote, i.cantidad, i.descripcion, i.estado, i.fecha_registro
                FROM incidencia i JOIN lote l ON l.id = i.lote_id
                JOIN producto p ON p.id = l.producto_id WHERE i.id = ?
                """, MAPEO_INCIDENCIA, id);
        return resultados.stream().findFirst();
    }

    @Override
    public long guardarIncidencia(IncidenciaFormulario formulario, String usuario) {
        Long id = jdbc.queryForObject("""
                INSERT INTO incidencia (pedido_id, lote_id, tipo, cantidad, descripcion, registrado_por)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """, Long.class, formulario.getPedidoId(), formulario.getLoteId(), formulario.getTipo(),
                formulario.getCantidad(), formulario.getDescripcion(), usuario);
        if (id == null) throw new IllegalStateException("No se pudo recuperar el registro de incidencia.");
        return id;
    }

    @Override
    public boolean devolucionValida(long pedidoId, long loteId, int cantidad) {
        List<Integer> asignadas = jdbc.query("""
                SELECT pl.cantidad FROM pedido_lote pl JOIN pedido pe ON pe.id = pl.pedido_id
                WHERE pl.pedido_id = ? AND pl.lote_id = ? AND pe.estado = 'DESPACHADO' FOR UPDATE OF pl
                """, (fila, numero) -> fila.getInt(1), pedidoId, loteId);
        if (asignadas.isEmpty()) return false;
        Integer devueltas = jdbc.queryForObject("""
                SELECT COALESCE(SUM(cantidad), 0) FROM incidencia
                WHERE pedido_id = ? AND lote_id = ? AND tipo = 'DEVOLUCION'
                  AND estado IN ('REGISTRADA', 'ACEPTADA')
                """, Integer.class, pedidoId, loteId);
        return asignadas.getFirst() - (devueltas == null ? 0 : devueltas) >= cantidad;
    }

    @Override
    public Optional<LoteStock> bloquearLote(long id) {
        List<LoteStock> lotes = jdbc.query("SELECT id, stock_actual FROM lote WHERE id = ? FOR UPDATE",
                (fila, numero) -> new LoteStock(fila.getLong("id"), fila.getInt("stock_actual")), id);
        return lotes.stream().findFirst();
    }

    @Override
    public boolean resolverIncidencia(long id, String estado, String usuario) {
        return jdbc.update("""
                UPDATE incidencia SET estado = ?, resuelto_por = ?, fecha_resolucion = CURRENT_TIMESTAMP
                WHERE id = ? AND estado = 'REGISTRADA'
                """, estado, usuario, id) == 1;
    }

    @Override
    public void aumentarStock(long loteId, int cantidad) {
        jdbc.update("UPDATE lote SET stock_actual = stock_actual + ? WHERE id = ?", cantidad, loteId);
    }

    @Override
    public Map<String, Long> resumenDashboard() {
        Map<String, Object> valores = jdbc.queryForMap("""
                SELECT
                  (SELECT COUNT(*) FROM producto WHERE activo = TRUE) AS productos,
                  (SELECT COUNT(*) FROM lote WHERE stock_actual > 0 AND fecha_vencimiento >= CURRENT_DATE) AS lotes,
                  (SELECT COUNT(*) FROM pedido WHERE estado IN ('PENDIENTE', 'PREPARADO')) AS pedidos_pendientes,
                  (SELECT COUNT(*) FROM incidencia WHERE estado = 'REGISTRADA') AS incidencias_pendientes
                """);
        return Map.of("productos", numero(valores.get("productos")),
                "lotes", numero(valores.get("lotes")),
                "pedidosPendientes", numero(valores.get("pedidos_pendientes")),
                "incidenciasPendientes", numero(valores.get("incidencias_pendientes")));
    }

    @Override
    public List<LoteInventario> lotesPorVencer(int dias) {
        return jdbc.query("""
                SELECT l.id, p.codigo AS producto_codigo, p.nombre AS producto_nombre,
                       pr.razon_social AS proveedor_nombre, l.codigo_lote, l.fecha_vencimiento,
                       l.cantidad_ingresada, l.stock_actual
                FROM lote l JOIN producto p ON p.id = l.producto_id
                JOIN proveedor pr ON pr.id = l.proveedor_id
                WHERE l.stock_actual > 0 AND l.fecha_vencimiento <= CURRENT_DATE + (? * INTERVAL '1 day')
                ORDER BY l.fecha_vencimiento, p.nombre
                """, MAPEO_LOTE, dias);
    }

    @Override
    public List<AlertaStock> productosBajoMinimo() {
        return jdbc.query("""
                SELECT p.codigo, p.nombre AS producto, p.stock_minimo,
                       COALESCE(SUM(CASE WHEN l.fecha_vencimiento >= CURRENT_DATE THEN l.stock_actual ELSE 0 END), 0) AS stock_disponible
                FROM producto p LEFT JOIN lote l ON l.producto_id = p.id
                WHERE p.activo = TRUE
                GROUP BY p.id, p.codigo, p.nombre, p.stock_minimo
                HAVING COALESCE(SUM(CASE WHEN l.fecha_vencimiento >= CURRENT_DATE THEN l.stock_actual ELSE 0 END), 0) < p.stock_minimo
                ORDER BY p.nombre
                """, (fila, numero) -> {
            AlertaStock alerta = new AlertaStock();
            alerta.setCodigo(fila.getString("codigo"));
            alerta.setProducto(fila.getString("producto"));
            alerta.setStockMinimo(fila.getInt("stock_minimo"));
            alerta.setStockDisponible(fila.getLong("stock_disponible"));
            return alerta;
        });
    }

    @Override
    public List<Map<String, Object>> movimientosRecientes(int limite) {
        return jdbc.queryForList("""
                SELECT m.fecha_registro, m.tipo, m.cantidad, m.referencia,
                       p.nombre AS producto, l.codigo_lote, m.registrado_por
                FROM movimiento_inventario m JOIN lote l ON l.id = m.lote_id
                JOIN producto p ON p.id = l.producto_id
                ORDER BY m.fecha_registro DESC LIMIT ?
                """, limite);
    }

    private static long numero(Object valor) {
        return valor instanceof Number n ? n.longValue() : 0L;
    }

    private static java.time.LocalDateTime toLocalDateTime(Timestamp valor) {
        return valor == null ? null : valor.toLocalDateTime();
    }
}
