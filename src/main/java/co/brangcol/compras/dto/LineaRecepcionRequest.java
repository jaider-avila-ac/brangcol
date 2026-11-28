package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record LineaRecepcionRequest(Integer orden, BigDecimal cantidad) {
}
