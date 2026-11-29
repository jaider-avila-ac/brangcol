package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AbonoCuentaResponse(String codigo, String numero, LocalDate fecha, String medios, BigDecimal valor,
		String estado, BigDecimal saldoAntes, BigDecimal saldoDespues) {
}
