package pe.apteka.controlador;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.apteka.servicio.ExportadorExcel;
import pe.apteka.servicio.OperacionServicio;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

@Controller
public class ReporteControlador {
    private static final String TIPO_EXCEL = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private final OperacionServicio operacionServicio;
    private final ExportadorExcel exportador;

    public ReporteControlador(OperacionServicio operacionServicio, ExportadorExcel exportador) {
        this.operacionServicio = operacionServicio;
        this.exportador = exportador;
    }

    @GetMapping("/reportes")
    public String reportes(Model modelo) {
        modelo.addAttribute("resumen", operacionServicio.resumenDashboard());
        modelo.addAttribute("productosBajoStock", operacionServicio.productosBajoMinimo());
        modelo.addAttribute("lotesPorVencer", operacionServicio.lotesPorVencer(90));
        modelo.addAttribute("movimientos", operacionServicio.movimientosRecientes(20));
        return "reportes";
    }

    @GetMapping(value = "/reportes/inventario.xlsx", produces = TIPO_EXCEL)
    public ResponseEntity<byte[]> exportarInventario() throws IOException {
        return archivo("inventario-apteka.xlsx", TIPO_EXCEL, exportador.inventario(operacionServicio.listarLotes()));
    }

    @GetMapping(value = "/reportes/movimientos.xlsx", produces = TIPO_EXCEL)
    public ResponseEntity<byte[]> exportarMovimientos() throws IOException {
        return archivo("movimientos-apteka.xlsx", TIPO_EXCEL, exportador.movimientos(operacionServicio.movimientosRecientes(5000)));
    }

    @GetMapping(value = "/reportes/inventario.csv", produces = "text/csv")
    public ResponseEntity<byte[]> inventarioCsv() {
        var csv = new StringBuilder("\uFEFFCódigo,Producto,Lote,Proveedor,Vencimiento,Cantidad ingresada,Stock actual\r\n");
        operacionServicio.listarLotes().forEach(lote -> csv.append(filaCsv(lote.getProductoCodigo(), lote.getProductoNombre(),
                lote.getCodigoLote(), lote.getProveedorNombre(), lote.getFechaVencimiento(), lote.getCantidadIngresada(), lote.getStockActual())));
        return archivo("inventario-apteka.csv", "text/csv;charset=UTF-8", csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping(value = "/reportes/movimientos.csv", produces = "text/csv")
    public ResponseEntity<byte[]> movimientosCsv() {
        var csv = new StringBuilder("\uFEFFFecha,Tipo,Cantidad,Referencia,Producto,Lote,Registrado por\r\n");
        operacionServicio.movimientosRecientes(5000).forEach(movimiento -> csv.append(filaCsv(movimiento.get("fecha_registro"),
                movimiento.get("tipo"), movimiento.get("cantidad"), movimiento.get("referencia"), movimiento.get("producto"),
                movimiento.get("codigo_lote"), movimiento.get("registrado_por"))));
        return archivo("movimientos-apteka.csv", "text/csv;charset=UTF-8", csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String filaCsv(Object... valores) {
        return Arrays.stream(valores)
                .map(valor -> valor == null ? "" : valor.toString())
                .map(texto -> "\"" + texto.replace("\"", "\"\"") + "\"")
                .collect(Collectors.joining(",", "", "\r\n"));
    }

    private ResponseEntity<byte[]> archivo(String nombre, String tipo, byte[] contenido) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nombre).build().toString())
                .contentType(MediaType.parseMediaType(tipo))
                .body(contenido);
    }
}
