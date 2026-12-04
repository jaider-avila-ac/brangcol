package co.brangcol.ventas.model;

import java.time.LocalDate;

// Linea de una venta a la que le falta anotar el material
public record MaterialPendiente(String venta, String numero, LocalDate fecha, String cliente, int orden, String descripcion, String item) {
}
