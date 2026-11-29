package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record ReglasPrecioResponse(BigDecimal rebajaMaxima, boolean veCosto, boolean autoriza) {
}
