package co.brangcol.cartera.dto;

import java.time.LocalDate;
import java.util.List;

public record ReciboRequest(String cliente, Boolean anticipo, LocalDate fecha, String observacion, List<MedioRequest> medios, List<AplicacionRequest> facturas) {
}
