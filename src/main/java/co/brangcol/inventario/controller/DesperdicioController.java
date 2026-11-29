package co.brangcol.inventario.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.inventario.dto.AnularDesperdicioRequest;
import co.brangcol.inventario.dto.DesperdicioRequest;
import co.brangcol.inventario.dto.DesperdicioResponse;
import co.brangcol.inventario.mapper.DesperdicioMapper;
import co.brangcol.inventario.service.DesperdicioService;

@RestController
@RequestMapping("/api/v1/inventario/desperdicios")
public class DesperdicioController {

	private final DesperdicioService desperdicioService;

	private final DesperdicioMapper desperdicioMapper;

	public DesperdicioController(DesperdicioService desperdicioService, DesperdicioMapper desperdicioMapper) {
		this.desperdicioService = desperdicioService;
		this.desperdicioMapper = desperdicioMapper;
	}

	@GetMapping
	public List<DesperdicioResponse> listar(@RequestParam(required = false) LocalDate desde,
			@RequestParam(required = false) LocalDate hasta, @RequestParam(required = false) String venta) {
		return desperdicioService.listar(desde, hasta, venta).stream().map(desperdicioMapper::aRespuesta).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DesperdicioResponse registrar(@RequestBody DesperdicioRequest request) {
		return desperdicioMapper.aRespuesta(desperdicioService.registrar(desperdicioMapper.aNuevo(request)));
	}

	@PostMapping("/{codigo}/anular")
	public DesperdicioResponse anular(@PathVariable String codigo, @RequestBody AnularDesperdicioRequest request) {
		return desperdicioMapper.aRespuesta(desperdicioService.anular(codigo, request.motivo()));
	}

}
