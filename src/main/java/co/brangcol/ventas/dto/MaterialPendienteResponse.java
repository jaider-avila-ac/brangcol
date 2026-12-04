package co.brangcol.ventas.dto;

import java.time.LocalDate;

public record MaterialPendienteResponse(String venta, String numero, LocalDate fecha, String cliente, int orden, String descripcion, String item) {
}
