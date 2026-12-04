package co.brangcol.ventas.model;

import java.time.LocalDate;

// fecha: solo las ventas de ese dia (opcional)
public record FiltroVentas(String texto, String clase, String cliente, boolean soloPendientes, LocalDate fecha, int pagina, int tamano) {
}
