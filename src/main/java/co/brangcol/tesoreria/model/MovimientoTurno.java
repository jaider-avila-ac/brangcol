package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MovimientoTurno(OffsetDateTime fecha, String concepto, String medio, String sentido, BigDecimal valor,
		String referencia) {
}
