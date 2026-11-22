package co.brangcol.tesoreria.model;

public record MedioPago(String codigo, String nombre, String medioDian, String medioDianNombre, boolean esEfectivo,
		String cuenta, String cuentaNombre, boolean requiereReferencia, boolean activo) {
}
