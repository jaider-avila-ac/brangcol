package co.brangcol.ventas.model;

import java.math.BigDecimal;

// Cuantas ventas se hicieron en un dia y cuanto suman (sin las anuladas)
public record ResumenDia(long ventas, BigDecimal total) {
}
