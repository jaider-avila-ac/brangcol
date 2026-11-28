package co.brangcol.compras.service;

import co.brangcol.compras.model.FiltroOrdenes;
import co.brangcol.compras.model.Orden;
import co.brangcol.compras.model.OrdenResumen;
import co.brangcol.compras.model.Pagina;

public interface OrdenCompraConsultaService {

	Pagina<OrdenResumen> listar(FiltroOrdenes filtro);

	Orden obtener(String codigo);

}
