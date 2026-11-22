package co.brangcol.compras.service;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.CompraResumen;
import co.brangcol.compras.model.CostoCompra;
import co.brangcol.compras.model.FiltroCompras;
import co.brangcol.compras.model.Pagina;

public interface CompraConsultaService {

	Pagina<CompraResumen> listar(FiltroCompras filtro);

	Compra obtener(String codigo);

	CostoCompra costo(String item, String proveedor);

}
