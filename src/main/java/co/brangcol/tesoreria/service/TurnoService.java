package co.brangcol.tesoreria.service;

import java.math.BigDecimal;
import java.util.List;

import co.brangcol.tesoreria.model.CajaTurno;
import co.brangcol.tesoreria.model.ConteoBillete;
import co.brangcol.tesoreria.model.DetalleTurno;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.model.Turno;

public interface TurnoService {

	List<CajaTurno> cajasDeVenta();

	DetalleTurno abrir(String caja, BigDecimal base);

	DetalleTurno cerrar(String codigo, List<ConteoBillete> billetes, String observacion);

	Pagina<Turno> listar(int pagina, int tamano);

	DetalleTurno detalle(String codigo);

}
