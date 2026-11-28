package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record DevolverSaldoRequest(BigDecimal valor, String cuenta, String medio) {
}
