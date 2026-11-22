package co.brangcol.producto.dto;

import java.math.BigDecimal;

// Unidades que ya tiene el producto al crearlo: cantidad en cualquier presentacion y costo por esa unidad
public record InicialDto(String bodega, BigDecimal cantidad, String presentacion, BigDecimal costo) {
}
