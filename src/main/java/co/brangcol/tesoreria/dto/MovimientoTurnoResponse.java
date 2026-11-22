package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record MovimientoTurnoResponse(OffsetDateTime fecha, String concepto, String medio, String sentido,
		BigDecimal valor, String referencia) {
}
