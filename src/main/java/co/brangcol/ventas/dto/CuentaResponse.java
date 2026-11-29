package co.brangcol.ventas.dto;

import java.util.List;

public record CuentaResponse(CuentaResumenResponse resumen, String clienteDocumento, String clienteDireccion,
		String clienteTelefono, String clienteCorreo, String observaciones, String motivoAnulacion,
		List<TrabajoCuentaResponse> trabajos, List<AbonoCuentaResponse> abonos) {
}
