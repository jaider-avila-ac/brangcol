package co.brangcol.reporte.model;

import java.math.BigDecimal;
import java.util.List;

public record Tablero(BigDecimal vendidoHoy, long ventasHoy, BigDecimal facturadoMes, BigDecimal cobradoMes, BigDecimal gastadoMes, BigDecimal desperdicioMes, EstadoFinanciero estado, List<PuntoSemana> semanas, List<PuntoMes> meses, List<GastoCategoria> gastos, List<ProductoVendido> productos) {
}
