package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record LineaCotizacion(int orden, String item, String presentacion, String descripcion, BigDecimal cantidad, String unidad, BigDecimal precio, BigDecimal descuentoPorcentaje, String impuesto, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal descuento, BigDecimal valorImpuesto, BigDecimal total, BigDecimal facturada, MedidaLinea medida) {
}
