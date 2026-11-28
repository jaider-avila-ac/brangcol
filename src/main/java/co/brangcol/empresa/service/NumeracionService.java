package co.brangcol.empresa.service;

import java.util.List;

import co.brangcol.empresa.model.CambioNumeracion;
import co.brangcol.empresa.model.Numeracion;

public interface NumeracionService {

	List<Numeracion> listar();

	List<Numeracion> configurar(String codigo, CambioNumeracion cambio);

}
