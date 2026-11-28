package co.brangcol.compras.service;

import co.brangcol.compras.model.NuevaOrden;
import co.brangcol.compras.model.Orden;

public interface OrdenCompraService {

	Orden registrar(NuevaOrden orden);

	Orden corregir(String codigo, NuevaOrden orden);

	Orden anular(String codigo, String motivo);

}
