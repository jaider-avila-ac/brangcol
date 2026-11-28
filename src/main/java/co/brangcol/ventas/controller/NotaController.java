package co.brangcol.ventas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.ventas.dto.NotaRequest;
import co.brangcol.ventas.dto.VentaResponse;
import co.brangcol.ventas.mapper.NotaMapper;
import co.brangcol.ventas.mapper.VentaMapper;
import co.brangcol.ventas.service.NotaService;

@RestController
@RequestMapping("/api/v1/ventas/{codigo}/notas")
public class NotaController {

	private final NotaService notaService;

	private final NotaMapper notaMapper;

	private final VentaMapper ventaMapper;

	public NotaController(NotaService notaService, NotaMapper notaMapper, VentaMapper ventaMapper) {
		this.notaService = notaService;
		this.notaMapper = notaMapper;
		this.ventaMapper = ventaMapper;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VentaResponse registrar(@PathVariable String codigo, @RequestBody NotaRequest request) {
		return ventaMapper.aRespuesta(notaService.registrar(codigo, notaMapper.aNueva(request)));
	}

}
