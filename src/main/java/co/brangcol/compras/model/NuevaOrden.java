package co.brangcol.compras.model;

import java.time.LocalDate;
import java.util.List;

public record NuevaOrden(String tipo, String proveedor, LocalDate entrega, String bodega, String condiciones, String observaciones, List<NuevaLineaOrden> lineas) {
}
