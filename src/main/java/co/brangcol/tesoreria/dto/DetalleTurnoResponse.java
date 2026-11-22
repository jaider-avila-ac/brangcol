package co.brangcol.tesoreria.dto;

import java.util.List;

public record DetalleTurnoResponse(TurnoResponse turno, List<MovimientoTurnoResponse> movimientos,
		List<ConteoBilleteDto> arqueo) {
}
