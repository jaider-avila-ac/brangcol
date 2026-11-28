package co.brangcol.reporte.dto;

import java.math.BigDecimal;

public record EstadoFinancieroResponse(BigDecimal dinero, BigDecimal nosDeben, BigDecimal vencido, BigDecimal debemos, BigDecimal inventario, BigDecimal anticiposClientes, long porAgotarse) {
}
