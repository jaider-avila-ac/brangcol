package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CuentaResumenResponse(String codigo, String numero, LocalDate fecha, String clienteCodigo, String cliente,
		String estado, int trabajos, BigDecimal total, BigDecimal abonado, BigDecimal falta, String factura,
		String facturaNumero) {
}
