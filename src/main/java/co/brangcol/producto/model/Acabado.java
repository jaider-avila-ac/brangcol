package co.brangcol.producto.model;

import java.math.BigDecimal;

public record Acabado(String codigo, String nombre, BigDecimal valorCm2, String material, String materialNombre,
		boolean activo) {
}
