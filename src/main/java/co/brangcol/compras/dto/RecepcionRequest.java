package co.brangcol.compras.dto;

import java.time.LocalDate;
import java.util.List;

public record RecepcionRequest(String bodega, LocalDate fecha, String observacion, List<LineaRecepcionRequest> lineas) {
}
