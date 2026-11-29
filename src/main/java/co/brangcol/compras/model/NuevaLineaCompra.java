package co.brangcol.compras.model;

import java.math.BigDecimal;

public record NuevaLineaCompra(String item, String presentacion, BigDecimal cantidad, BigDecimal costo, String concepto, String descripcion, BigDecimal valor, String impuesto, Integer ordenLinea, BigDecimal contenido) {
}
