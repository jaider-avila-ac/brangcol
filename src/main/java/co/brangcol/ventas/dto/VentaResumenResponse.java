package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VentaResumenResponse(String codigo, String numero, String clase, LocalDate fecha, String cliente, String vendedor, String formaPago, LocalDate vencimiento, String estado, String estadoPago, BigDecimal total, BigDecimal saldo) {
}
