package co.brangcol.cartera.model;

import java.time.LocalDate;
import java.util.List;

public record NuevoRecibo(String cliente, boolean anticipo, LocalDate fecha, String observacion, List<NuevoMedio> medios, List<NuevaAplicacion> facturas) {
}
