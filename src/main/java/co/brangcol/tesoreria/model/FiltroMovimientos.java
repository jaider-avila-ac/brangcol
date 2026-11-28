package co.brangcol.tesoreria.model;

import java.time.LocalDate;

public record FiltroMovimientos(String tipo, String texto, LocalDate desde, LocalDate hasta, int pagina, int tamano) {
}
