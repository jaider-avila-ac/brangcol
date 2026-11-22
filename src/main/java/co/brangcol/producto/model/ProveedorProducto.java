package co.brangcol.producto.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProveedorProducto(String tercero, String nombre, String documento, String codigoProveedor,
		BigDecimal ultimoCosto, LocalDate fechaUltimoCosto) {
}
