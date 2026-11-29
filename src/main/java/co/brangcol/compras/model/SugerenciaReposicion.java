package co.brangcol.compras.model;

import java.math.BigDecimal;

public record SugerenciaReposicion(String item, String nombre, String unidad, BigDecimal existencia, BigDecimal minimo,
		BigDecimal maximo, BigDecimal sugerido, BigDecimal ultimoCosto, String proveedor, String proveedorNombre) {
}
