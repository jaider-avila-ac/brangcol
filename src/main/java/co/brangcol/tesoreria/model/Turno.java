package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Turno(String codigo, String caja, String cajaNombre, String cajero, OffsetDateTime abiertoEn,
		BigDecimal baseInicial, OffsetDateTime cerradoEn, BigDecimal efectivoEsperado, BigDecimal efectivoContado,
		BigDecimal diferencia, String estado, String observacion) {
}
