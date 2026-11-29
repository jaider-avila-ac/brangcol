package co.brangcol.ventas.model;

import java.time.LocalDate;

public record TrabajoCuenta(LocalDate fecha, LineaVenta linea) {
}
