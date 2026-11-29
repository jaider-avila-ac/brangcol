package co.brangcol.producto.model;

import java.math.BigDecimal;
import java.util.List;

// Como se cobra un producto: por unidad, por area (cm2, rollo opcional) o por medida fija
public record MedidaProducto(String formaCobro, BigDecimal anchoRollo, BigDecimal valorCm2, boolean usaMultiplicadores,
		List<MedidaFija> medidasFijas, BigDecimal costoUnidad) {
}
