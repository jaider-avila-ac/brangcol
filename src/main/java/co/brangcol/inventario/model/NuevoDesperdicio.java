package co.brangcol.inventario.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NuevoDesperdicio(String item, BigDecimal cantidad, String en, String bodega, String motivo,
		LocalDate fecha, String causa, String venta, Integer linea) {
}
