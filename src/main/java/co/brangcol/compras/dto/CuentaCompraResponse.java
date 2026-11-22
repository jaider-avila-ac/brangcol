package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record CuentaCompraResponse(String cuenta, String nombre, BigDecimal debito, BigDecimal credito, String detalle) {
}
