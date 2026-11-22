package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record ProveedorProductoRequest(String codigoProveedor, BigDecimal ultimoCosto) {
}
