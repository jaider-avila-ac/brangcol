package co.brangcol.cartera.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ReciboResponse(String codigo, String numero, String tipo, LocalDate fecha, String clienteCodigo, String cliente, String clienteDocumento, BigDecimal valor, BigDecimal aplicado, BigDecimal aFavor, String estado, String observacion, String motivoAnulacion, String recibidoPor, String cuenta, String cuentaNumero, BigDecimal saldoAntes, BigDecimal saldoDespues, List<MedioReciboResponse> medios, List<AplicacionReciboResponse> facturas) {
}
