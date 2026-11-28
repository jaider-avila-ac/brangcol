package co.brangcol.reporte.dto;

import java.math.BigDecimal;

public record ProductoVendidoResponse(String producto, String unidad, BigDecimal cantidad, BigDecimal ventas) {
}
