package co.brangcol.producto.model;

import java.math.BigDecimal;

public record ExistenciaInicial(String bodega, BigDecimal cantidad, String presentacion, BigDecimal costo) {
}
