package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrdenResponse(String codigo, String numero, String tipo, int revision, LocalDate fecha, LocalDate entrega, String proveedorCodigo, String proveedor, String proveedorDocumento, String proveedorDireccion, String proveedorTelefono, String proveedorCorreo, String bodegaCodigo, String bodega, String estado, BigDecimal subtotal, BigDecimal impuesto, BigDecimal total, String condiciones, String observaciones, String motivoAnulacion, List<LineaOrdenResponse> lineas, List<CompraResumenResponse> compras) {
}
