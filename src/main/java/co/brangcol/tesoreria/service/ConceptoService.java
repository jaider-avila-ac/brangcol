package co.brangcol.tesoreria.service;

import java.util.List;

import co.brangcol.tesoreria.model.Concepto;
import co.brangcol.tesoreria.model.DatosConcepto;

public interface ConceptoService {

	List<Concepto> listar();

	List<Concepto> crear(DatosConcepto datos);

	List<Concepto> actualizar(String codigo, DatosConcepto datos);

}
