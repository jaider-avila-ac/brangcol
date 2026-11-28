package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record EdadClienteResponse(String codigo, String nombre, String documento, BigDecimal vigente, BigDecimal dias1a30, BigDecimal dias31a60, BigDecimal dias61a90, BigDecimal mas90, BigDecimal total, BigDecimal saldoFavor) {
}
