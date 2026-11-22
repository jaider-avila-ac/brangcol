package co.brangcol.tesoreria.model;

public record DatosMedioPago(String nombre, String medioDian, String cuenta, Boolean requiereReferencia,
		Boolean activo) {
}
