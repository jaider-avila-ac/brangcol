package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TurnoResponse(String codigo, String caja, String cajaNombre, String cajero, OffsetDateTime abiertoEn,
		BigDecimal baseInicial, OffsetDateTime cerradoEn, BigDecimal efectivoEsperado, BigDecimal efectivoContado,
		BigDecimal diferencia, String estado, String observacion) {
}
