package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record MedidaProductoRequest(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2,
		Boolean usaMultiplicadores) {
}
