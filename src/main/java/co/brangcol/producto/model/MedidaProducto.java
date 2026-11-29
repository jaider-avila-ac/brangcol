package co.brangcol.producto.model;

import java.math.BigDecimal;
import java.util.List;

// Como se cobra un producto: por unidad o por area (cm2, rollo opcional) con sus factores de precio
public record MedidaProducto(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2, List<BigDecimal> factoresPrecio,
		BigDecimal costoUnidad) {
}
