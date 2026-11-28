package co.brangcol.empresa.model;

public record Numeracion(String codigo, String tipo, String tipoNombre, String nombre, String prefijo,
		long siguiente, Integer digitos, String ejemplo, boolean conResolucion, boolean activa) {
}
