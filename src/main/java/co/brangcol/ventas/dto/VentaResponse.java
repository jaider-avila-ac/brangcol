package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record VentaResponse(String codigo, String numero, String clase, LocalDate fecha, OffsetDateTime emitidaEn, String clienteCodigo, String cliente, String clienteDocumento, String clienteDireccion, String clienteMunicipio, String clienteTelefono, String clienteCorreo, boolean consumidorFinal, String vendedor, String bodega, String cotizacion, String cotizacionNumero, String formaPago, LocalDate vencimiento, String estado, String estadoPago, BigDecimal subtotal, BigDecimal descuento, BigDecimal impuesto, BigDecimal total, BigDecimal pagado, BigDecimal saldo, String observaciones, String motivoAnulacion, List<LineaVentaResponse> lineas, List<PagoVentaResponse> pagos, List<NotaVentaResponse> notas) {
}
