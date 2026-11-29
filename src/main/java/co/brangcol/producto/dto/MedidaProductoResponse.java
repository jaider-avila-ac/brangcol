package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record MedidaProductoResponse(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2,
		boolean usaMultiplicadores, BigDecimal costoUnidad) {
}
