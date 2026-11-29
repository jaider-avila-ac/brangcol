package co.brangcol.producto.model;

import java.math.BigDecimal;
import java.util.List;

// Como se cobra un producto: por unidad o por area (cm2, ancho fijo opcional) con sus factores de precio
public record MedidaProducto(String formaCobro, BigDecimal anchoFijo, BigDecimal valorCm2, BigDecimal valorCm2Minimo,
		List<BigDecimal> factoresPrecio,
		BigDecimal costoUnidad) {
}
