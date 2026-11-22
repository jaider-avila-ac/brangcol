package co.brangcol.tesoreria.dto;

public record ConceptoResponse(String codigo, String nombre, String tipo, String padre, String padreNombre,
		boolean esAgrupador, String cuentaContable, String cuentaContableNombre, boolean sistema, boolean activo) {
}
