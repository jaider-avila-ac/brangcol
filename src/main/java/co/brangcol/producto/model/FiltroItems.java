package co.brangcol.producto.model;

public record FiltroItems(String texto, String tipo, String categoria, String bodega, boolean soloComponentes,
		boolean soloVendibles, boolean soloBajoMinimo, boolean incluirInactivos, int pagina, int tamano) {
}
