package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record LineaVenta(int orden, String item, String descripcion, BigDecimal cantidad, String unidad, BigDecimal precio, BigDecimal descuentoPorcentaje, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal descuento, BigDecimal impuesto, BigDecimal total, MedidaLinea medida) {
}
