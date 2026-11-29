package co.brangcol.ventas.dto;

import java.time.LocalDate;
import java.util.List;

import co.brangcol.cartera.dto.MedioRequest;

public record AbonoCuentaRequest(LocalDate fecha, String observacion, List<MedioRequest> medios) {
}
