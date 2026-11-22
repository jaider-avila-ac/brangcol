package co.brangcol.tesoreria.model;

public record Concepto(String codigo, String nombre, String tipo, String padre, String padreNombre, boolean esAgrupador,
		String cuentaContable, String cuentaContableNombre, boolean sistema, boolean activo) {
}
