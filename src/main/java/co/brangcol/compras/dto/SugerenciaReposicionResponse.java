package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record SugerenciaReposicionResponse(String item, String nombre, String unidad, BigDecimal existencia,
		BigDecimal minimo, BigDecimal maximo, BigDecimal sugerido, BigDecimal ultimoCosto, String proveedor,
		String proveedorNombre) {
}
