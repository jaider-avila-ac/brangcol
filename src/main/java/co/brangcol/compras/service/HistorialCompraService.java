package co.brangcol.compras.service;

import java.util.List;

import co.brangcol.compras.model.CompraDeProducto;

public interface HistorialCompraService {

	List<CompraDeProducto> deProducto(String item);

}
