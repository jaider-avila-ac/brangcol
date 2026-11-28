package co.brangcol.reporte.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PuntoSemana(LocalDate semana, BigDecimal total, long documentos) {
}
