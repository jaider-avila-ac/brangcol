package co.brangcol.compras.service;

import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoProveedor;
import co.brangcol.compras.model.NuevoPago;

public interface PagoProveedorService {

	PagoProveedor pagar(NuevoPago pago);

	PagoProveedor anular(String codigo, String motivo);

	Pagina<PagoProveedor> listar(int pagina, int tamano);

}
