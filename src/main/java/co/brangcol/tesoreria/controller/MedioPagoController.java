package co.brangcol.tesoreria.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.tesoreria.dto.MedioPagoRequest;
import co.brangcol.tesoreria.dto.MedioPagoResponse;
import co.brangcol.tesoreria.mapper.MedioPagoMapper;
import co.brangcol.tesoreria.service.MedioPagoService;

@RestController
@RequestMapping("/api/v1/tesoreria/medios-pago")
public class MedioPagoController {

	private final MedioPagoService medioPagoService;

	private final MedioPagoMapper medioPagoMapper;

	public MedioPagoController(MedioPagoService medioPagoService, MedioPagoMapper medioPagoMapper) {
		this.medioPagoService = medioPagoService;
		this.medioPagoMapper = medioPagoMapper;
	}

	@GetMapping
	public List<MedioPagoResponse> listar() {
		return medioPagoMapper.aRespuestas(medioPagoService.listar());
	}

	@PostMapping
	public List<MedioPagoResponse> crear(@RequestBody MedioPagoRequest request) {
		return medioPagoMapper.aRespuestas(medioPagoService.crear(medioPagoMapper.aDatos(request)));
	}

	@PutMapping("/{codigo}")
	public List<MedioPagoResponse> actualizar(@PathVariable String codigo, @RequestBody MedioPagoRequest request) {
		return medioPagoMapper.aRespuestas(medioPagoService.actualizar(codigo, medioPagoMapper.aDatos(request)));
	}

}
