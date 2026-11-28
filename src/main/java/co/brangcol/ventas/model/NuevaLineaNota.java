package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record NuevaLineaNota(Integer facturaLinea, BigDecimal cantidad, BigDecimal precio, String descripcion, BigDecimal valor, String impuesto) {
}
