package co.brangcol.reporte.dto;

import java.math.BigDecimal;
import java.util.List;

public record TableroResponse(BigDecimal vendidoHoy, long ventasHoy, BigDecimal facturadoMes, BigDecimal cobradoMes, BigDecimal gastadoMes, BigDecimal desperdicioMes, EstadoFinancieroResponse estado, List<PuntoSemanaResponse> semanas, List<PuntoMesResponse> meses, List<GastoCategoriaResponse> gastos, List<ProductoVendidoResponse> productos) {
}
