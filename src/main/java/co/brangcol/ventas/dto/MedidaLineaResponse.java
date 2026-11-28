package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.util.List;

public record MedidaLineaResponse(BigDecimal ancho, BigDecimal alto, String acabado, String acabadoNombre, List<MaterialLineaResponse> materiales) {
}
