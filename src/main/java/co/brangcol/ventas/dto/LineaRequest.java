package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record LineaRequest(String item, String presentacion, BigDecimal cantidad, BigDecimal precio, BigDecimal descuento, String descripcion, String impuesto, Integer cotizacionLinea) {
}
