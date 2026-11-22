package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CotizacionEncabezado(String codigo, String numero, int revision, LocalDate fecha, int vigencia, LocalDate venceEn, String clienteCodigo, String cliente, String clienteDocumento, String clienteDireccion, String clienteTelefono, String clienteCorreo, String vendedorCodigo, String vendedor, String estado, boolean mostrarTotal, BigDecimal subtotal, BigDecimal descuento, BigDecimal impuesto, BigDecimal total, String condiciones, String observaciones, String motivoAnulacion) {
}
