package co.brangcol.producto.service;

import java.util.List;

import co.brangcol.producto.model.DatosProveedorProducto;
import co.brangcol.producto.model.ProveedorProducto;

public interface ProveedorProductoService {

	List<ProveedorProducto> listar(String item);

	List<ProveedorProducto> guardar(String item, String tercero, DatosProveedorProducto datos);

	List<ProveedorProducto> quitar(String item, String tercero);

}
