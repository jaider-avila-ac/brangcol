package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record AbonoRequest(String compra, BigDecimal valor) {
}
