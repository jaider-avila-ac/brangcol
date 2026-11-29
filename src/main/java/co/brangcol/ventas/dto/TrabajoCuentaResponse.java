package co.brangcol.ventas.dto;

import java.time.LocalDate;

public record TrabajoCuentaResponse(LocalDate fecha, LineaVentaResponse linea) {
}
