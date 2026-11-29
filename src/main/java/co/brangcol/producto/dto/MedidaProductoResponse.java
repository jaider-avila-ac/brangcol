package co.brangcol.producto.dto;

import java.math.BigDecimal;
import java.util.List;

public record MedidaProductoResponse(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2,
		boolean usaMultiplicadores, List<MedidaFijaDto> medidasFijas, BigDecimal costoUnidad) {
}
