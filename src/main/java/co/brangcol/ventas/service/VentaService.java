package co.brangcol.ventas.service;

import co.brangcol.ventas.model.NuevaVenta;
import co.brangcol.ventas.model.Venta;

public interface VentaService {

	Venta registrar(NuevaVenta venta);

	Venta anular(String codigo, String motivo);

}
