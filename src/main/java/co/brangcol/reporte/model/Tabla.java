package co.brangcol.reporte.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record Tabla(String nombre, String titulo, String subtitulo, LocalDate desde, LocalDate hasta, List<Columna> columnas, List<Map<String, Object>> filas, Map<String, Object> totales, long totalFilas, int pagina, int totalPaginas) {
}
