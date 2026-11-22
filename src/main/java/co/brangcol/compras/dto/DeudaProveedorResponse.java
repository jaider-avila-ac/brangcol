package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record DeudaProveedorResponse(String codigo, String nombre, BigDecimal vigente, BigDecimal vencido, BigDecimal total, BigDecimal saldoFavor) {
}
