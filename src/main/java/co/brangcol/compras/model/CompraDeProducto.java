package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraDeProducto(String compra, String numero, LocalDate fecha, String proveedor, BigDecimal cantidad, String unidad, BigDecimal costoUnidad, BigDecimal costoBase, String estado) {
}
