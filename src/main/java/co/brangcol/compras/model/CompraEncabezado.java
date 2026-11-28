package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompraEncabezado(String codigo, String numero, LocalDate fecha, String proveedorCodigo, String proveedor, boolean proveedorGeneral, String facturaProveedor, String bodega, String formaPago, LocalDate vencimiento, String estado, String estadoPago, BigDecimal subtotal, BigDecimal impuesto, BigDecimal retencion, BigDecimal total, BigDecimal pagado, BigDecimal saldo, String observaciones, String motivoAnulacion, String estadoRecepcion, String ordenCodigo, String ordenNumero) {
}
