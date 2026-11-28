package co.brangcol.tesoreria.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;
import co.brangcol.tesoreria.dto.AnularMovimientoRequest;
import co.brangcol.tesoreria.dto.GastoRequest;
import co.brangcol.tesoreria.dto.IngresoRequest;
import co.brangcol.tesoreria.dto.MovimientoTesoreriaResponse;
import co.brangcol.tesoreria.dto.TrasladoRequest;
import co.brangcol.tesoreria.mapper.MovimientoDineroMapper;
import co.brangcol.tesoreria.model.FiltroMovimientos;
import co.brangcol.tesoreria.service.MovimientoDineroService;

@RestController
@RequestMapping("/api/v1/tesoreria")
public class MovimientoDineroController {

	private final MovimientoDineroService movimientoDineroService;

	private final MovimientoDineroMapper movimientoDineroMapper;

	public MovimientoDineroController(MovimientoDineroService movimientoDineroService, MovimientoDineroMapper movimientoDineroMapper) {
		this.movimientoDineroService = movimientoDineroService;
		this.movimientoDineroMapper = movimientoDineroMapper;
	}

	@GetMapping("/movimientos")
	public PageResponse<MovimientoTesoreriaResponse> listar(@RequestParam(required = false) String tipo,
			@RequestParam(required = false) String texto,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		FiltroMovimientos filtro = new FiltroMovimientos(Textos.vacioANulo(tipo), Textos.vacioANulo(texto), desde, hasta,
				numero, tam);
		return movimientoDineroMapper.aPagina(movimientoDineroService.listar(filtro), numero, tam);
	}

	@PostMapping("/ingresos")
	@ResponseStatus(HttpStatus.CREATED)
	public MovimientoTesoreriaResponse ingreso(@RequestBody IngresoRequest request) {
		return movimientoDineroMapper.aRespuesta(movimientoDineroService.registrarIngreso(movimientoDineroMapper.aIngreso(request)));
	}

	@PostMapping("/gastos")
	@ResponseStatus(HttpStatus.CREATED)
	public MovimientoTesoreriaResponse gasto(@RequestBody GastoRequest request) {
		return movimientoDineroMapper.aRespuesta(movimientoDineroService.registrarGasto(movimientoDineroMapper.aGasto(request)));
	}

	@PostMapping("/traslados")
	@ResponseStatus(HttpStatus.CREATED)
	public MovimientoTesoreriaResponse traslado(@RequestBody TrasladoRequest request) {
		return movimientoDineroMapper.aRespuesta(movimientoDineroService.registrarTraslado(movimientoDineroMapper.aTraslado(request)));
	}

	@PostMapping("/movimientos/{tipo}/{codigo}/anular")
	public MovimientoTesoreriaResponse anular(@PathVariable String tipo, @PathVariable String codigo,
			@RequestBody AnularMovimientoRequest request) {
		return movimientoDineroMapper.aRespuesta(movimientoDineroService.anular(tipo, codigo, request.motivo()));
	}

}
