package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record AplicacionRequest(String factura, BigDecimal valor) {
}
