package co.brangcol.reporte.model;

import java.util.List;

public record DefinicionReporte(String nombre, String titulo, String descripcion, String grupo, boolean conFechas, boolean sumar, String sql, List<Columna> columnas) {
}
