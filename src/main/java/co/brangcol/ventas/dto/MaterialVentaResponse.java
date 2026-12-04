package co.brangcol.ventas.dto;

import java.util.List;

public record MaterialVentaResponse(int orden, String estado, List<MaterialSalidaResponse> materiales) {
}
