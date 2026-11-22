package co.brangcol.tesoreria.dto;

public record ConceptoRequest(String nombre, String tipo, String padre, Boolean esAgrupador, String cuentaContable,
		Boolean activo) {
}
