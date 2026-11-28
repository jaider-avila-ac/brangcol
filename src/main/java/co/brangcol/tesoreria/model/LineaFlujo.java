package co.brangcol.tesoreria.model;

import java.math.BigDecimal;

public record LineaFlujo(String sentido, String categoria, String concepto, BigDecimal valor) {
}
