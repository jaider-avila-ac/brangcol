package co.brangcol.compras.model;

import java.time.LocalDate;
import java.util.List;

public record NuevaRecepcion(String bodega, LocalDate fecha, String observacion, List<LineaRecepcion> lineas) {
}
