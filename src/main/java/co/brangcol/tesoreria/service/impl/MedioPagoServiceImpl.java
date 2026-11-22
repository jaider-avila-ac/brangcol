package co.brangcol.tesoreria.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.tesoreria.model.DatosMedioPago;
import co.brangcol.tesoreria.model.MedioPago;
import co.brangcol.tesoreria.repository.MedioPagoRepository;
import co.brangcol.tesoreria.service.MedioPagoService;

// Los medios de pago los ve cualquiera que venda o cobre; solo quien administra cajas los cambia (lo exige la base)
@Service
public class MedioPagoServiceImpl implements MedioPagoService {

	private final MedioPagoRepository medioPagoRepository;

	public MedioPagoServiceImpl(MedioPagoRepository medioPagoRepository) {
		this.medioPagoRepository = medioPagoRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<MedioPago> listar() {
		return medioPagoRepository.listar();
	}

	@Override
	@Transactional
	public List<MedioPago> crear(DatosMedioPago datos) {
		validar(datos, null);
		medioPagoRepository.crear(datos);
		return medioPagoRepository.listar();
	}

	@Override
	@Transactional
	public List<MedioPago> actualizar(String codigo, DatosMedioPago datos) {
		validar(datos, codigo);
		if (datos.activo() == null) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Indique si está activo");
		}
		if (medioPagoRepository.actualizar(codigo, datos) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Medio de pago no encontrado");
		}
		return medioPagoRepository.listar();
	}

	private void validar(DatosMedioPago d, String codigo) {
		if (d.nombre() == null || d.nombre().isBlank() || d.nombre().length() > 40) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el nombre (máximo 40 letras)");
		}
		if (d.medioDian() == null) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Elija qué tipo de pago es");
		}
		if (medioPagoRepository.nombreUsado(d.nombre(), codigo)) {
			throw new NegocioException(HttpStatus.CONFLICT, "Ya existe un medio de pago con ese nombre");
		}
	}

}
