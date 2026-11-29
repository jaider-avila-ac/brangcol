package co.brangcol.compras.model;

import java.math.BigDecimal;

public record LineaCompra(int orden, String item, String concepto, String descripcion, BigDecimal cantidad, String unidad, BigDecimal costo, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal impuesto, BigDecimal total, BigDecimal devuelta, BigDecimal recibida, BigDecimal contenido, String unidadBase) {
}
