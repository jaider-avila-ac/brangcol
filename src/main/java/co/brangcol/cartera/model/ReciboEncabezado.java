package co.brangcol.cartera.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReciboEncabezado(String codigo, String numero, String tipo, LocalDate fecha, String clienteCodigo, String cliente, String clienteDocumento, BigDecimal valor, BigDecimal aplicado, BigDecimal aFavor, String estado, String observacion, String motivoAnulacion, String recibidoPor, String cuenta, String cuentaNumero, BigDecimal saldoAntes, BigDecimal saldoDespues) {
}
