package co.brangcol.ventas.dto;

import java.util.List;

public record CotizacionRequest(String cliente, String vendedor, Integer vigencia, Boolean mostrarTotal, String condiciones, String observaciones, List<LineaRequest> lineas, String autorizacion) {
}
