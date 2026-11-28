package co.brangcol.compras.model;

import java.util.List;

public record Orden(OrdenEncabezado encabezado, List<LineaOrden> lineas, List<CompraResumen> compras) {
}
