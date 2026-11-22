package co.brangcol.tesoreria.service.impl;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.tesoreria.model.Concepto;
import co.brangcol.tesoreria.model.DatosConcepto;
import co.brangcol.tesoreria.repository.ConceptoRepository;
import co.brangcol.tesoreria.service.ConceptoService;

@Service
public class ConceptoServiceImpl implements ConceptoService {

	private static final Set<String> TIPOS = Set.of("INGRESO", "EGRESO");

	private final ConceptoRepository conceptoRepository;

	private final VerificadorPermisos permisos;

	public ConceptoServiceImpl(ConceptoRepository conceptoRepository, VerificadorPermisos permisos) {
		this.conceptoRepository = conceptoRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Concepto> listar() {
		permisos.exigir("tesoreria:movimiento:consultar");
		return conceptoRepository.listar();
	}

	@Override
	@Transactional
	public List<Concepto> crear(DatosConcepto datos) {
		if (!TIPOS.contains(datos.tipo())) {
			fallar("Elija si es un ingreso o un gasto");
		}
		validarNombre(datos);
		conceptoRepository.crear(datos);
		return conceptoRepository.listar();
	}

	@Override
	@Transactional
	public List<Concepto> actualizar(String codigo, DatosConcepto datos) {
		validarNombre(datos);
		if (datos.activo() == null) {
			fallar("Indique si está activo");
		}
		if (conceptoRepository.actualizar(codigo, datos) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Concepto no encontrado");
		}
		return conceptoRepository.listar();
	}

	private void validarNombre(DatosConcepto d) {
		if (d.nombre() == null || d.nombre().isBlank() || d.nombre().length() > 80) {
			fallar("Escriba el nombre (máximo 80 letras)");
		}
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
