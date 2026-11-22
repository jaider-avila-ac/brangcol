package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CostoCompraResponse(BigDecimal costoProveedor, LocalDate fechaProveedor, BigDecimal ultimoCosto, BigDecimal costoPromedio, BigDecimal precioVenta) {
}
