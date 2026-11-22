package co.brangcol.ventas.model;

import java.util.List;

public record Cotizacion(CotizacionEncabezado encabezado, List<LineaCotizacion> lineas, List<RevisionCotizacion> revisiones, List<VentaResumen> facturas) {
}
