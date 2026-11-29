package co.brangcol.compras.dto;

import java.time.LocalDate;
import java.util.List;

public record OrdenRequest(String tipo, String proveedor, LocalDate entrega, String bodega, String condiciones, String observaciones, List<LineaOrdenRequest> lineas) {
}
