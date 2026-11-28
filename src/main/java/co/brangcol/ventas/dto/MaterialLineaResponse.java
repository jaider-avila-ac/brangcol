package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record MaterialLineaResponse(String item, String nombre, BigDecimal cantidad, String unidad, String origen) {
}
