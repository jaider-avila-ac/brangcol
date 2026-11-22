package co.brangcol.tesoreria.controller;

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

import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;
import co.brangcol.tesoreria.dto.AbrirTurnoRequest;
import co.brangcol.tesoreria.dto.CajaTurnoResponse;
import co.brangcol.tesoreria.dto.CerrarTurnoRequest;
import co.brangcol.tesoreria.dto.DetalleTurnoResponse;
import co.brangcol.tesoreria.dto.TurnoResponse;
import co.brangcol.tesoreria.mapper.TurnoMapper;
import co.brangcol.tesoreria.service.TurnoService;

@RestController
@RequestMapping("/api/v1/tesoreria/turnos")
public class TurnoController {

	private final TurnoService turnoService;

	private final TurnoMapper turnoMapper;

	public TurnoController(TurnoService turnoService, TurnoMapper turnoMapper) {
		this.turnoService = turnoService;
		this.turnoMapper = turnoMapper;
	}

	@GetMapping
	public PageResponse<TurnoResponse> listar(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		return turnoMapper.aPagina(turnoService.listar(numero, tam), numero, tam);
	}

	@GetMapping("/cajas")
	public List<CajaTurnoResponse> cajasDeVenta() {
		return turnoMapper.aCajas(turnoService.cajasDeVenta());
	}

	@GetMapping("/{codigo}")
	public DetalleTurnoResponse detalle(@PathVariable String codigo) {
		return turnoMapper.aDetalle(turnoService.detalle(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DetalleTurnoResponse abrir(@RequestBody AbrirTurnoRequest request) {
		return turnoMapper.aDetalle(turnoService.abrir(Textos.vacioANulo(request.caja()), request.base()));
	}

	@PostMapping("/{codigo}/cerrar")
	public DetalleTurnoResponse cerrar(@PathVariable String codigo, @RequestBody CerrarTurnoRequest request) {
		return turnoMapper.aDetalle(
				turnoService.cerrar(codigo, turnoMapper.aBilletes(request.billetes()), request.observacion()));
	}

}
