package co.brangcol.ventas.model;

public record FiltroVentas(String texto, String clase, String cliente, boolean soloPendientes, int pagina, int tamano) {
}
