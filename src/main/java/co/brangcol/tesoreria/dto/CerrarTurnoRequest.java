package co.brangcol.tesoreria.dto;

import java.util.List;

public record CerrarTurnoRequest(List<ConteoBilleteDto> billetes, String observacion) {
}
