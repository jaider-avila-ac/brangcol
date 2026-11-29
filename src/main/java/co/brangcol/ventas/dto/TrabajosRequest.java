package co.brangcol.ventas.dto;

import java.util.List;

public record TrabajosRequest(List<LineaRequest> lineas, String autorizacion) {
}
