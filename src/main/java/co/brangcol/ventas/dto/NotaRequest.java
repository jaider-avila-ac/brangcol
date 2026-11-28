package co.brangcol.ventas.dto;

import java.util.List;

public record NotaRequest(String tipo, Integer concepto, String motivo, Boolean devuelveInventario, List<LineaNotaRequest> lineas) {
}
