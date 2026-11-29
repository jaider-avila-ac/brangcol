package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record LineaCompraRequest(String item, String presentacion, BigDecimal cantidad, BigDecimal costo, String concepto, String descripcion, BigDecimal valor, String impuesto, Integer ordenLinea, BigDecimal contenido) {
}
