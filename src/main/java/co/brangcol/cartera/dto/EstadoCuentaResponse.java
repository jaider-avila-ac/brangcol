package co.brangcol.cartera.dto;

import java.util.List;

public record EstadoCuentaResponse(ClienteCarteraResponse cliente, ResumenCarteraResponse resumen, List<FacturaCarteraResponse> facturas, List<ReciboResumenResponse> recibos) {
}
