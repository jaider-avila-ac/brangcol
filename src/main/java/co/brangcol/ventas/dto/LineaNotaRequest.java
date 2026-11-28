package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record LineaNotaRequest(Integer facturaLinea, BigDecimal cantidad, BigDecimal precio, String descripcion, BigDecimal valor, String impuesto) {
}
