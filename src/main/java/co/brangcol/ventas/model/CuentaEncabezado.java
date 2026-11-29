package co.brangcol.ventas.model;

public record CuentaEncabezado(CuentaResumen resumen, String facturaBorrador, String clienteDocumento,
		String clienteDireccion, String clienteTelefono, String clienteCorreo, String observaciones,
		String motivoAnulacion) {
}
