package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record MaterialSalidaResponse(String material, BigDecimal cantidad, String unidad, String origen) {
}
