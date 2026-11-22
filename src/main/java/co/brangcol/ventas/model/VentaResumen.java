package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VentaResumen(String codigo, String numero, String clase, LocalDate fecha, String cliente, String vendedor, String formaPago, LocalDate vencimiento, String estado, String estadoPago, BigDecimal total, BigDecimal saldo) {
}
