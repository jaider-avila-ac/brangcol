package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoProveedor(String codigo, String numero, LocalDate fecha, String tipo, String proveedor, String cuenta, String medio, BigDecimal valor, String estado) {
}
