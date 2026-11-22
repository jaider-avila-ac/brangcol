package co.brangcol.tesoreria.model;

import java.util.List;

public record DetalleTurno(Turno turno, List<MovimientoTurno> movimientos, List<ConteoBillete> arqueo) {
}
