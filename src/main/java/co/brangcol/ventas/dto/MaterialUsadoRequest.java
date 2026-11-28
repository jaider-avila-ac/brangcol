package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record MaterialUsadoRequest(String item, BigDecimal cantidad, String en) {
}
