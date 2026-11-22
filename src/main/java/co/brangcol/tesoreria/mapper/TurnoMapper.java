package co.brangcol.tesoreria.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.web.PageResponse;
import co.brangcol.tesoreria.dto.CajaTurnoResponse;
import co.brangcol.tesoreria.dto.ConteoBilleteDto;
import co.brangcol.tesoreria.dto.DetalleTurnoResponse;
import co.brangcol.tesoreria.dto.MovimientoTurnoResponse;
import co.brangcol.tesoreria.dto.TurnoResponse;
import co.brangcol.tesoreria.model.CajaTurno;
import co.brangcol.tesoreria.model.ConteoBillete;
import co.brangcol.tesoreria.model.DetalleTurno;
import co.brangcol.tesoreria.model.MovimientoTurno;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.model.Turno;

@Component
public class TurnoMapper {

	public List<ConteoBillete> aBilletes(List<ConteoBilleteDto> billetes) {
		List<ConteoBillete> resultado = new ArrayList<>();
		if (billetes == null) {
			return resultado;
		}
		for (ConteoBilleteDto b : billetes) {
			resultado.add(new ConteoBillete(b.denominacion(), b.cantidad()));
		}
		return resultado;
	}

	public TurnoResponse aRespuesta(Turno t) {
		return new TurnoResponse(t.codigo(), t.caja(), t.cajaNombre(), t.cajero(), t.abiertoEn(), t.baseInicial(),
				t.cerradoEn(), t.efectivoEsperado(), t.efectivoContado(), t.diferencia(), t.estado(), t.observacion());
	}

	public DetalleTurnoResponse aDetalle(DetalleTurno d) {
		List<MovimientoTurnoResponse> movimientos = new ArrayList<>();
		for (MovimientoTurno m : d.movimientos()) {
			movimientos.add(new MovimientoTurnoResponse(m.fecha(), m.concepto(), m.medio(), m.sentido(), m.valor(),
					m.referencia()));
		}
		List<ConteoBilleteDto> arqueo = new ArrayList<>();
		for (ConteoBillete b : d.arqueo()) {
			arqueo.add(new ConteoBilleteDto(b.denominacion(), b.cantidad()));
		}
		return new DetalleTurnoResponse(aRespuesta(d.turno()), movimientos, arqueo);
	}

	public PageResponse<TurnoResponse> aPagina(Pagina<Turno> pagina, int numero, int tamano) {
		List<TurnoResponse> contenido = new ArrayList<>();
		for (Turno t : pagina.items()) {
			contenido.add(aRespuesta(t));
		}
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(contenido, numero, tamano, pagina.total(), paginas);
	}

	public List<CajaTurnoResponse> aCajas(List<CajaTurno> cajas) {
		List<CajaTurnoResponse> respuestas = new ArrayList<>();
		for (CajaTurno c : cajas) {
			respuestas.add(new CajaTurnoResponse(c.caja(), c.nombre(), c.turno(), c.cajero(), c.abiertoEn(), c.esMio()));
		}
		return respuestas;
	}

}
