package co.brangcol.producto.model;

import java.math.BigDecimal;

// Como se cobra un producto: por unidad o por area (cm2, rollo opcional)
public record MedidaProducto(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2, boolean usaMultiplicadores,
		BigDecimal costoUnidad) {
}
