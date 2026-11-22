package co.brangcol.compras.model;

import java.math.BigDecimal;

public record CuentaCompra(String cuenta, String nombre, BigDecimal debito, BigDecimal credito, String detalle) {
}
