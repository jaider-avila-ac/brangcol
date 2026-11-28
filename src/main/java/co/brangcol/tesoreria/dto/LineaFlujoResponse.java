package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;

public record LineaFlujoResponse(String sentido, String categoria, String concepto, BigDecimal valor) {
}
