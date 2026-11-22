package co.brangcol.parametro.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.parametro.dto.MedioDianResponse;
import co.brangcol.parametro.mapper.MedioDianMapper;
import co.brangcol.parametro.service.MedioDianService;

@RestController
@RequestMapping("/api/v1/parametros/medios-pago")
public class MedioDianController {

	private final MedioDianService medioDianService;

	private final MedioDianMapper medioDianMapper;

	public MedioDianController(MedioDianService medioDianService, MedioDianMapper medioDianMapper) {
		this.medioDianService = medioDianService;
		this.medioDianMapper = medioDianMapper;
	}

	@GetMapping
	public List<MedioDianResponse> listar() {
		return medioDianMapper.aRespuestas(medioDianService.listar());
	}

}
