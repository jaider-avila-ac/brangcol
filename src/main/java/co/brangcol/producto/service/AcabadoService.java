package co.brangcol.producto.service;

import java.util.List;

import co.brangcol.producto.model.Acabado;
import co.brangcol.producto.model.DatosAcabado;

public interface AcabadoService {

	List<Acabado> listar();

	List<Acabado> crear(DatosAcabado datos);

	List<Acabado> actualizar(String codigo, DatosAcabado datos);

}
