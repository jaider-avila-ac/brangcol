package co.brangcol.reporte.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PuntoSemanaResponse(LocalDate semana, BigDecimal total, long documentos) {
}
