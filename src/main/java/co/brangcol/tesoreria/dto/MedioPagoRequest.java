package co.brangcol.tesoreria.dto;

public record MedioPagoRequest(String nombre, String medioDian, String cuenta, Boolean requiereReferencia,
		Boolean activo) {
}
