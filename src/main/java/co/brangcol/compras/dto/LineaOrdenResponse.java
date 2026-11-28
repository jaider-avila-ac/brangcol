package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record LineaOrdenResponse(int orden, String item, String presentacion, String descripcion, BigDecimal cantidad, String unidad, BigDecimal costo, BigDecimal impuestoPorcentaje, BigDecimal subtotal, BigDecimal impuesto, BigDecimal total, BigDecimal comprada) {
}
