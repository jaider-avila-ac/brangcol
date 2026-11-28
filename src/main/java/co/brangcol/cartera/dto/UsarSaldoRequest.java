package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record UsarSaldoRequest(String factura, BigDecimal valor) {
}
