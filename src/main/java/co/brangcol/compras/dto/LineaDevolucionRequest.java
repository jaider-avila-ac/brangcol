package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record LineaDevolucionRequest(Integer orden, BigDecimal cantidad) {
}
