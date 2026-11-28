package co.brangcol.compras.model;

import java.math.BigDecimal;

public record LineaOrden(int orden, String item, String presentacion, String descripcion, BigDecimal cantidad, String unidad, BigDecimal costo, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal impuesto, BigDecimal total, BigDecimal comprada) {
}
