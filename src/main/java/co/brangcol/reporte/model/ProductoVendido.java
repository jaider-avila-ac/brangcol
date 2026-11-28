package co.brangcol.reporte.model;

import java.math.BigDecimal;

public record ProductoVendido(String producto, String unidad, BigDecimal cantidad, BigDecimal ventas) {
}
