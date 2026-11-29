package co.brangcol.reporte.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record TablaResponse(String nombre, String titulo, String subtitulo, LocalDate desde, LocalDate hasta, List<ColumnaResponse> columnas, List<Map<String, Object>> filas, Map<String, Object> totales, long totalFilas, int pagina, int totalPaginas) {
}
