package co.brangcol.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DesperdicioRequest(String item, BigDecimal cantidad, String en, String venta, String bodega, String motivo,
		LocalDate fecha) {
}
