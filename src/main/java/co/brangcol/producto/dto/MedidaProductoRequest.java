package co.brangcol.producto.dto;

import java.math.BigDecimal;
import java.util.List;

public record MedidaProductoRequest(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2,
		Boolean usaMultiplicadores, List<MedidaFijaDto> medidasFijas) {
}
