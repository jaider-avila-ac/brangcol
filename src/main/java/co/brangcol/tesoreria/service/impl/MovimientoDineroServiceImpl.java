package co.brangcol.tesoreria.service.impl;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.tesoreria.model.FiltroMovimientos;
import co.brangcol.tesoreria.model.MovimientoTesoreria;
import co.brangcol.tesoreria.model.NuevoGasto;
import co.brangcol.tesoreria.model.NuevoIngreso;
import co.brangcol.tesoreria.model.NuevoTraslado;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.repository.MovimientoDineroRepository;
import co.brangcol.tesoreria.service.MovimientoDineroService;

@Service
public class MovimientoDineroServiceImpl implements MovimientoDineroService {

	private static final Set<String> TIPOS = Set.of("INGRESO", "GASTO", "TRASLADO");

	private final MovimientoDineroRepository movimientoDineroRepository;

	private final MovimientoDineroJson movimientoDineroJson;

	private final VerificadorPermisos permisos;

	public MovimientoDineroServiceImpl(MovimientoDineroRepository movimientoDineroRepository, MovimientoDineroJson movimientoDineroJson,
			VerificadorPermisos permisos) {
		this.movimientoDineroRepository = movimientoDineroRepository;
		this.movimientoDineroJson = movimientoDineroJson;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<MovimientoTesoreria> listar(FiltroMovimientos filtro) {
		permisos.exigir("tesoreria:movimiento:consultar");
		if (filtro.tipo() != null && !TIPOS.contains(filtro.tipo())) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Tipo de movimiento inválido");
		}
		return movimientoDineroRepository.listar(filtro);
	}

	@Override
	@Transactional
	public MovimientoTesoreria registrarIngreso(NuevoIngreso ingreso) {
		return buscar("INGRESO", movimientoDineroRepository.registrarIngreso(movimientoDineroJson.ingreso(ingreso)));
	}

	@Override
	@Transactional
	public MovimientoTesoreria registrarGasto(NuevoGasto gasto) {
		return buscar("GASTO", movimientoDineroRepository.registrarGasto(movimientoDineroJson.gasto(gasto)));
	}

	@Override
	@Transactional
	public MovimientoTesoreria registrarTraslado(NuevoTraslado traslado) {
		return buscar("TRASLADO", movimientoDineroRepository.registrarTraslado(movimientoDineroJson.traslado(traslado)));
	}

	@Override
	@Transactional
	public MovimientoTesoreria anular(String tipo, String codigo, String motivo) {
		if (!TIPOS.contains(tipo)) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Tipo de movimiento inválido");
		}
		if (motivo == null || motivo.trim().length() < 5 || motivo.trim().length() > 300) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el motivo de la anulación");
		}
		movimientoDineroRepository.anular(tipo, codigo, motivo.trim());
		return buscar(tipo, codigo);
	}

	private MovimientoTesoreria buscar(String tipo, String codigo) {
		MovimientoTesoreria movimiento = movimientoDineroRepository.buscar(tipo, codigo);
		if (movimiento == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Movimiento no encontrado");
		}
		return movimiento;
	}

}
