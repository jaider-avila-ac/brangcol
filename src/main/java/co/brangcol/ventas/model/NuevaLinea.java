package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record NuevaLinea(String item, String presentacion, BigDecimal cantidad, BigDecimal precio, BigDecimal descuento, String descripcion, String impuesto, Integer cotizacionLinea) {
}
