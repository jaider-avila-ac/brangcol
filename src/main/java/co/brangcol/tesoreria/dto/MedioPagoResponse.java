package co.brangcol.tesoreria.dto;

public record MedioPagoResponse(String codigo, String nombre, String medioDian, String medioDianNombre,
		boolean esEfectivo, String cuenta, String cuentaNombre, boolean requiereReferencia, boolean activo) {
}
