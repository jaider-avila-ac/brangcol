package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record LineaVentaResponse(int orden, String item, String descripcion, BigDecimal cantidad, String unidad, BigDecimal precio, BigDecimal descuentoPorcentaje, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal descuento, BigDecimal impuesto, BigDecimal total, MedidaLineaResponse medida) {
}
