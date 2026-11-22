package co.brangcol.inventario.model;

import java.math.BigDecimal;

public record ExistenciaBodega(String bodega, String nombre, BigDecimal cantidad, BigDecimal minimo) {
}
