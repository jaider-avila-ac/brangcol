package co.brangcol.producto.dto;

import java.math.BigDecimal;
import java.util.List;

public record MedidaProductoRequest(String formaCobro, BigDecimal anchoFijo, BigDecimal valorCm2, BigDecimal valorCm2Minimo,
		List<BigDecimal> factoresPrecio) {
}
