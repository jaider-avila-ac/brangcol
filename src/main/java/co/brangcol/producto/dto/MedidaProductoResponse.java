package co.brangcol.producto.dto;

import java.math.BigDecimal;
import java.util.List;

public record MedidaProductoResponse(String formaCobro, BigDecimal anchoFijo, BigDecimal valorCm2,
		List<BigDecimal> factoresPrecio, BigDecimal costoUnidad) {
}
