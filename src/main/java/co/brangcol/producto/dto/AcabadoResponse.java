package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record AcabadoResponse(String codigo, String nombre, BigDecimal valorCm2, String material, String materialNombre,
		boolean activo) {
}
