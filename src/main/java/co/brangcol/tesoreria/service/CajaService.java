package co.brangcol.tesoreria.service;

import java.util.List;

import co.brangcol.tesoreria.model.Caja;
import co.brangcol.tesoreria.model.DatosCaja;

public interface CajaService {

	List<Caja> listar();

	List<Caja> crear(DatosCaja datos);

	List<Caja> actualizar(String codigo, DatosCaja datos);

}
