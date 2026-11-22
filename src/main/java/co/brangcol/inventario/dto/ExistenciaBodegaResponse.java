package co.brangcol.inventario.dto;

import java.math.BigDecimal;

public record ExistenciaBodegaResponse(String bodega, String nombre, BigDecimal cantidad, BigDecimal minimo) {
}
