package co.brangcol.ventas.dto;

import java.time.LocalDate;

public record FacturarCuentaRequest(LocalDate vencimiento) {
}
