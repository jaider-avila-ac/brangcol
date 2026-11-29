package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record ReglasPrecio(BigDecimal rebajaMaxima, boolean veCosto, boolean autoriza) {
}
