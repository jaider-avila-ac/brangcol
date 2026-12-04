package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record ResumenDiaResponse(long ventas, BigDecimal total) {
}
