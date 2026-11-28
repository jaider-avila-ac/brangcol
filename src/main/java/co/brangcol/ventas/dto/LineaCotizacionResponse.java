package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record LineaCotizacionResponse(int orden, String item, String presentacion, String descripcion, BigDecimal cantidad, String unidad, BigDecimal precio, BigDecimal descuentoPorcentaje, String impuesto, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal descuento, BigDecimal valorImpuesto, BigDecimal total, BigDecimal facturada, MedidaLineaResponse medida) {
}
