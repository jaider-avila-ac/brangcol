package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.util.List;

public record CuentaProveedorResponse(String codigo, String nombre, BigDecimal saldoFavor, List<CompraResumenResponse> pendientes) {
}
