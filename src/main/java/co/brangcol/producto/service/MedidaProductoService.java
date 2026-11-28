package co.brangcol.producto.service;

import java.math.BigDecimal;
import java.util.List;

import co.brangcol.producto.model.MedidaProducto;

public interface MedidaProductoService {

	MedidaProducto obtener(String codigo);

	MedidaProducto guardar(String codigo, MedidaProducto medida);

	List<BigDecimal> multiplicadores();

	List<BigDecimal> guardarMultiplicadores(List<BigDecimal> multiplicadores);

}
