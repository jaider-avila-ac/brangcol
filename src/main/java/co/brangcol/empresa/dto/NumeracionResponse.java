package co.brangcol.empresa.dto;

public record NumeracionResponse(String codigo, String tipo, String tipoNombre, String nombre, String prefijo,
		long siguiente, Integer digitos, String ejemplo, boolean conResolucion, boolean activa) {
}
