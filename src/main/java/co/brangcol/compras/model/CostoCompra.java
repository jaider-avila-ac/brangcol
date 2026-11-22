package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CostoCompra(BigDecimal costoProveedor, LocalDate fechaProveedor, BigDecimal ultimoCosto, BigDecimal costoPromedio, BigDecimal precioVenta) {
}
