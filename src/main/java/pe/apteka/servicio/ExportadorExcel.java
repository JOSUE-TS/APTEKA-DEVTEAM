package pe.apteka.servicio;

import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFTable;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;
import pe.apteka.modelo.LoteInventario;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Component
public class ExportadorExcel {
    private static final int FILA_ENCABEZADOS = 3;

    public byte[] inventario(List<LoteInventario> lotes) throws IOException {
        return crearLibro("Inventario", "Inventario por lotes", lotes,
                List.of("Código", "Producto", "Lote", "Proveedor", "Vencimiento", "Cantidad ingresada", "Stock actual"),
                List.of(20, 44, 24, 40, 20, 23, 18),
                lote -> new Object[]{lote.getProductoCodigo(), lote.getProductoNombre(), lote.getCodigoLote(),
                        lote.getProveedorNombre(), lote.getFechaVencimiento(), lote.getCantidadIngresada(), lote.getStockActual()});
    }

    public byte[] movimientos(List<Map<String, Object>> registros) throws IOException {
        return crearLibro("Movimientos", "Movimientos de inventario", registros,
                List.of("Fecha", "Tipo", "Cantidad", "Referencia", "Producto", "Lote", "Registrado por"),
                List.of(23, 19, 15, 25, 44, 24, 25),
                movimiento -> new Object[]{movimiento.get("fecha_registro"), movimiento.get("tipo"),
                        movimiento.get("cantidad"), movimiento.get("referencia"), movimiento.get("producto"),
                        movimiento.get("codigo_lote"), movimiento.get("registrado_por")});
    }

    private <T> byte[] crearLibro(String nombreHoja, String titulo, List<T> registros, List<String> encabezados,
                                  List<Integer> anchos, Function<T, Object[]> valoresDe) throws IOException {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            XSSFSheet hoja = libro.createSheet(nombreHoja);
            hoja.setDisplayGridlines(false);
            hoja.createFreezePane(0, FILA_ENCABEZADOS + 1);
            int ultimaColumna = encabezados.size() - 1;
            hoja.addMergedRegion(new CellRangeAddress(0, 0, 0, ultimaColumna));
            Row filaTitulo = hoja.createRow(0);
            filaTitulo.setHeightInPoints(30);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue("APTEKA Perú · " + titulo);
            Font fuente = libro.createFont();
            fuente.setFontHeightInPoints((short) 15);
            fuente.setBold(true);
            fuente.setColor(IndexedColors.DARK_TEAL.getIndex());
            CellStyle estiloTitulo = libro.createCellStyle();
            estiloTitulo.setFont(fuente);
            estiloTitulo.setVerticalAlignment(VerticalAlignment.CENTER);
            celdaTitulo.setCellStyle(estiloTitulo);
            hoja.addMergedRegion(new CellRangeAddress(1, 1, 0, ultimaColumna));
            String resumen = registros.isEmpty() ? "Sin registros" : "Registros exportados: " + registros.size();
            hoja.createRow(1).createCell(0).setCellValue(resumen);

            Row filaEncabezados = hoja.createRow(FILA_ENCABEZADOS);
            filaEncabezados.setHeightInPoints(23);
            for (int i = 0; i < encabezados.size(); i++) {
                filaEncabezados.createCell(i).setCellValue(encabezados.get(i));
                hoja.setColumnWidth(i, 256 * anchos.get(i));
            }

            CellStyle estiloFecha = libro.createCellStyle();
            estiloFecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy"));
            CellStyle estiloFechaHora = libro.createCellStyle();
            estiloFechaHora.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy hh:mm"));
            CellStyle estiloTexto = libro.createCellStyle();
            estiloTexto.setWrapText(true);
            for (T registro : registros) {
                Row fila = hoja.createRow(hoja.getLastRowNum() + 1);
                Object[] valores = valoresDe.apply(registro);
                for (int i = 0; i < valores.length; i++) {
                    Object valor = valores[i];
                    Cell celda = fila.createCell(i);
                    if (valor instanceof Timestamp marca) valor = marca.toLocalDateTime();
                    if (valor instanceof LocalDate fecha) {
                        celda.setCellValue(fecha);
                        celda.setCellStyle(estiloFecha);
                    } else if (valor instanceof LocalDateTime fechaHora) {
                        celda.setCellValue(fechaHora);
                        celda.setCellStyle(estiloFechaHora);
                    } else if (valor instanceof Number numero) {
                        celda.setCellValue(numero.doubleValue());
                    } else if (valor != null) {
                        celda.setCellValue(valor.toString());
                        celda.setCellStyle(estiloTexto);
                    }
                }
            }

            // Espacio para la primera fila de una tabla de excel.
            int ultimaFila = FILA_ENCABEZADOS + Math.max(1, registros.size());
            AreaReference area = new AreaReference(new CellReference(FILA_ENCABEZADOS, 0),
                    new CellReference(ultimaFila, ultimaColumna), SpreadsheetVersion.EXCEL2007);
            XSSFTable tabla = hoja.createTable(area);
            tabla.setName("Tabla" + nombreHoja);
            tabla.setDisplayName(tabla.getName());
            tabla.setStyleName("TableStyleMedium2");
            tabla.getCTTable().getTableStyleInfo().setShowRowStripes(true);
            tabla.getCTTable().addNewAutoFilter().setRef(area.formatAsString());

            libro.write(salida);
            return salida.toByteArray();
        }
    }
}
