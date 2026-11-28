package co.brangcol.cartera.dto;

import java.util.List;

public record EdadesResponse(TotalesEdadesResponse totales, List<EdadClienteResponse> clientes) {
}
