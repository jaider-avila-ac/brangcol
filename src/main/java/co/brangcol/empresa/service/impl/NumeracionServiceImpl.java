package co.brangcol.empresa.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.empresa.model.CambioNumeracion;
import co.brangcol.empresa.model.Numeracion;
import co.brangcol.empresa.repository.NumeracionRepository;
import co.brangcol.empresa.service.NumeracionService;
import co.brangcol.shared.error.NegocioException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class NumeracionServiceImpl implements NumeracionService {

	private final NumeracionRepository numeracionRepository;

	private final JsonMapper jsonMapper;

	public NumeracionServiceImpl(NumeracionRepository numeracionRepository, JsonMapper jsonMapper) {
		this.numeracionRepository = numeracionRepository;
		this.jsonMapper = jsonMapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Numeracion> listar() {
		return numeracionRepository.listar();
	}

	@Override
	@Transactional
	public List<Numeracion> configurar(String codigo, CambioNumeracion c) {
		if (c.siguiente() == null) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el número siguiente");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("prefijo", c.prefijo());
		json.put("siguiente", c.siguiente());
		json.put("digitos", c.digitos());
		numeracionRepository.configurar(codigo, jsonMapper.writeValueAsString(json));
		return numeracionRepository.listar();
	}

}
