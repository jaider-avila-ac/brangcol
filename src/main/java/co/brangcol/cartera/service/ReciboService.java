package co.brangcol.cartera.service;

import co.brangcol.cartera.model.FiltroRecibos;
import co.brangcol.cartera.model.NuevoRecibo;
import co.brangcol.cartera.model.Pagina;
import co.brangcol.cartera.model.Recibo;
import co.brangcol.cartera.model.ReciboResumen;

public interface ReciboService {

	Pagina<ReciboResumen> listar(FiltroRecibos filtro);

	Recibo obtener(String codigo);

	Recibo registrar(NuevoRecibo recibo);

	Recibo anular(String codigo, String motivo);

}
