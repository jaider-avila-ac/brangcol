package co.brangcol.compras.service;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.NuevaRecepcion;

public interface RecepcionService {

	Compra recibir(String compra, NuevaRecepcion recepcion);

	Compra anular(String recepcion, String motivo);

}
