package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FlujoCajaResponse(LocalDate desde, LocalDate hasta, BigDecimal saldoInicial, BigDecimal entradas, BigDecimal salidas, BigDecimal saldoFinal, List<LineaFlujoResponse> lineas, ResumenPeriodoResponse resumen) {
}
