package co.brangcol.tesoreria.service.impl;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.shared.texto.Textos;
import co.brangcol.tesoreria.model.CajaTurno;
import co.brangcol.tesoreria.model.ConteoBillete;
import co.brangcol.tesoreria.model.DetalleTurno;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.model.Turno;
import co.brangcol.tesoreria.repository.TurnoRepository;
import co.brangcol.tesoreria.service.TurnoService;

@Service
public class TurnoServiceImpl implements TurnoService {

	// Billetes y monedas colombianos que se cuentan en el arqueo
	private static final Set<Integer> DENOMINACIONES = Set.of(50, 100, 200, 500, 1000, 2000, 5000, 10000, 20000, 50000,
			100000);

	private final TurnoRepository turnoRepository;

	private final VerificadorPermisos permisos;

	public TurnoServiceImpl(TurnoRepository turnoRepository, VerificadorPermisos permisos) {
		this.turnoRepository = turnoRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CajaTurno> cajasDeVenta() {
		permisos.exigir("ventas:turno:gestionar");
		return turnoRepository.cajasDeVenta();
	}

	@Override
	@Transactional
	public DetalleTurno abrir(String caja, BigDecimal base) {
		if (caja == null) {
			fallar("Elija la caja");
		}
		String codigo = turnoRepository.abrir(caja, base == null ? BigDecimal.ZERO : base);
		return armar(codigo);
	}

	@Override
	@Transactional
	public DetalleTurno cerrar(String codigo, List<ConteoBillete> billetes, String observacion) {
		turnoRepository.cerrar(codigo, aJson(billetes), Textos.vacioANulo(observacion));
		return armar(codigo);
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<Turno> listar(int pagina, int tamano) {
		permisos.exigir("tesoreria:movimiento:consultar");
		return turnoRepository.listar(pagina, tamano);
	}

	// El cajero ve su propio turno; el resto necesita permiso para ver cajas
	@Override
	@Transactional(readOnly = true)
	public DetalleTurno detalle(String codigo) {
		if (!turnoRepository.esMio(codigo)) {
			permisos.exigir("tesoreria:movimiento:consultar");
		}
		return armar(codigo);
	}

	private DetalleTurno armar(String codigo) {
		Turno turno = turnoRepository.obtener(codigo);
		if (turno == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Turno no encontrado");
		}
		return new DetalleTurno(turno, turnoRepository.movimientos(codigo), turnoRepository.arqueo(codigo));
	}

	private String aJson(List<ConteoBillete> billetes) {
		StringBuilder json = new StringBuilder("[");
		Set<Integer> vistas = new HashSet<>();
		if (billetes != null) {
			for (ConteoBillete b : billetes) {
				if (b.denominacion() == null || !DENOMINACIONES.contains(b.denominacion())) {
					fallar("Hay un billete o moneda que no existe");
				}
				if (!vistas.add(b.denominacion())) {
					fallar("Un billete o moneda aparece dos veces");
				}
				if (b.cantidad() == null || b.cantidad() < 0) {
					fallar("Las cantidades del conteo no pueden ser negativas");
				}
				if (b.cantidad() == 0) {
					continue;
				}
				if (json.length() > 1) {
					json.append(',');
				}
				json.append("{\"denominacion\":").append(b.denominacion()).append(",\"cantidad\":").append(b.cantidad())
					.append('}');
			}
		}
		return json.append(']').toString();
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
