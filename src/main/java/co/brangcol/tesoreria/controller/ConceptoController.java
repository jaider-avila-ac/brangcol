package co.brangcol.tesoreria.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.tesoreria.dto.ConceptoRequest;
import co.brangcol.tesoreria.dto.ConceptoResponse;
import co.brangcol.tesoreria.mapper.ConceptoMapper;
import co.brangcol.tesoreria.service.ConceptoService;

@RestController
@RequestMapping("/api/v1/tesoreria/conceptos")
public class ConceptoController {

	private final ConceptoService conceptoService;

	private final ConceptoMapper conceptoMapper;

	public ConceptoController(ConceptoService conceptoService, ConceptoMapper conceptoMapper) {
		this.conceptoService = conceptoService;
		this.conceptoMapper = conceptoMapper;
	}

	@GetMapping
	public List<ConceptoResponse> listar() {
		return conceptoMapper.aRespuestas(conceptoService.listar());
	}

	@PostMapping
	public List<ConceptoResponse> crear(@RequestBody ConceptoRequest request) {
		return conceptoMapper.aRespuestas(conceptoService.crear(conceptoMapper.aDatos(request)));
	}

	@PutMapping("/{codigo}")
	public List<ConceptoResponse> actualizar(@PathVariable String codigo, @RequestBody ConceptoRequest request) {
		return conceptoMapper.aRespuestas(conceptoService.actualizar(codigo, conceptoMapper.aDatos(request)));
	}

}
