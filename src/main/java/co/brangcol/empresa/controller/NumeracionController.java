package co.brangcol.empresa.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.empresa.dto.NumeracionRequest;
import co.brangcol.empresa.dto.NumeracionResponse;
import co.brangcol.empresa.mapper.NumeracionMapper;
import co.brangcol.empresa.service.NumeracionService;

@RestController
@RequestMapping("/api/v1/empresa/numeraciones")
public class NumeracionController {

	private final NumeracionService numeracionService;

	private final NumeracionMapper numeracionMapper;

	public NumeracionController(NumeracionService numeracionService, NumeracionMapper numeracionMapper) {
		this.numeracionService = numeracionService;
		this.numeracionMapper = numeracionMapper;
	}

	@GetMapping
	public List<NumeracionResponse> listar() {
		return numeracionService.listar().stream().map(numeracionMapper::aRespuesta).toList();
	}

	@PutMapping("/{codigo}")
	public List<NumeracionResponse> configurar(@PathVariable String codigo, @RequestBody NumeracionRequest request) {
		return numeracionService.configurar(codigo, numeracionMapper.aCambio(request)).stream()
				.map(numeracionMapper::aRespuesta).toList();
	}

}
