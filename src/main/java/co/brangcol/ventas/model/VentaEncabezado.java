package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record VentaEncabezado(String codigo, String numero, String clase, LocalDate fecha, OffsetDateTime emitidaEn, String clienteCodigo, String cliente, String clienteDocumento, String clienteDireccion, String clienteMunicipio, String clienteTelefono, String clienteCorreo, boolean consumidorFinal, String vendedor, String bodega, String cotizacion, String cotizacionNumero, String formaPago, LocalDate vencimiento, String estado, String estadoPago, BigDecimal subtotal, BigDecimal descuento, BigDecimal impuesto, BigDecimal total, BigDecimal pagado, BigDecimal saldo, String observaciones, String motivoAnulacion) {
}
