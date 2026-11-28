package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record FlujoCaja(LocalDate desde, LocalDate hasta, BigDecimal saldoInicial, BigDecimal entradas, BigDecimal salidas, BigDecimal saldoFinal, List<LineaFlujo> lineas, ResumenPeriodo resumen) {
}
