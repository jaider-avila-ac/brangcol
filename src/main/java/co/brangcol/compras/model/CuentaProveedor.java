package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.util.List;

public record CuentaProveedor(String codigo, String nombre, BigDecimal saldoFavor, List<CompraResumen> pendientes) {
}
