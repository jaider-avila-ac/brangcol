package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraResumen(String codigo, String numero, LocalDate fecha, String proveedor, String facturaProveedor, String formaPago, LocalDate vencimiento, String estado, String estadoPago, String estadoRecepcion, BigDecimal total, BigDecimal saldo) {
}
