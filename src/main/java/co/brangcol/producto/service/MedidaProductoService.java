package co.brangcol.producto.service;

import co.brangcol.producto.model.MedidaProducto;

public interface MedidaProductoService {

	MedidaProducto obtener(String codigo);

	MedidaProducto guardar(String codigo, MedidaProducto medida);

}
