package co.brangcol.tesoreria.model;

public record DatosConcepto(String nombre, String tipo, String padre, Boolean esAgrupador, String cuentaContable,
		Boolean activo) {
}
