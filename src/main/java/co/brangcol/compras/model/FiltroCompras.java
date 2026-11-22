package co.brangcol.compras.model;

public record FiltroCompras(String texto, String proveedor, boolean soloPendientes, int pagina, int tamano) {
}
