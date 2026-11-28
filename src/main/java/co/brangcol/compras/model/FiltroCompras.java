package co.brangcol.compras.model;

public record FiltroCompras(String texto, String proveedor, boolean soloPendientes, boolean porRecibir, int pagina, int tamano) {
}
