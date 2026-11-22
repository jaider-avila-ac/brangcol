package co.brangcol.compras.model;

import java.math.BigDecimal;

public record DeudaProveedor(String codigo, String nombre, BigDecimal vigente, BigDecimal vencido, BigDecimal total, BigDecimal saldoFavor) {
}
