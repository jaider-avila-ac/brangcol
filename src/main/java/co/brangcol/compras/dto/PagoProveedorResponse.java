package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoProveedorResponse(String codigo, String numero, LocalDate fecha, String tipo, String proveedor, String cuenta, String medio, BigDecimal valor, String estado) {
}
