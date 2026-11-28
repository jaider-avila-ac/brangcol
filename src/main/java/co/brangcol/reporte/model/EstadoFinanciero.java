package co.brangcol.reporte.model;

import java.math.BigDecimal;

public record EstadoFinanciero(BigDecimal dinero, BigDecimal nosDeben, BigDecimal vencido, BigDecimal debemos, BigDecimal inventario, BigDecimal anticiposClientes, long porAgotarse) {
}
