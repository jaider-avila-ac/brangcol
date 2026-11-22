package co.brangcol.compras.dto;

import java.util.List;

public record DevolucionRequest(String motivo, List<LineaDevolucionRequest> lineas) {
}
