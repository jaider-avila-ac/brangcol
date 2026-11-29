package co.brangcol.ventas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.ventas.dto.AbonoCuentaRequest;
import co.brangcol.ventas.dto.AbrirCuentaRequest;
import co.brangcol.ventas.dto.AnularCuentaRequest;
import co.brangcol.ventas.dto.CuentaResponse;
import co.brangcol.ventas.dto.CuentaResumenResponse;
import co.brangcol.ventas.dto.FacturarCuentaRequest;
import co.brangcol.ventas.dto.TrabajosRequest;
import co.brangcol.ventas.mapper.CuentaAbiertaMapper;
import co.brangcol.ventas.mapper.VentaMapper;
import co.brangcol.ventas.service.CuentaAbiertaService;

@RestController
@RequestMapping("/api/v1/ventas/cuentas")
public class CuentaAbiertaController {

	private final CuentaAbiertaService cuentaService;

	private final CuentaAbiertaMapper cuentaMapper;

	private final VentaMapper ventaMapper;

	public CuentaAbiertaController(CuentaAbiertaService cuentaService, CuentaAbiertaMapper cuentaMapper,
			VentaMapper ventaMapper) {
		this.cuentaService = cuentaService;
		this.cuentaMapper = cuentaMapper;
		this.ventaMapper = ventaMapper;
	}

	@GetMapping
	public List<CuentaResumenResponse> listar(@RequestParam(required = false) String estado,
			@RequestParam(required = false) String texto) {
		return cuentaService.listar(estado, texto).stream().map(cuentaMapper::aResumen).toList();
	}

	@GetMapping("/{codigo}")
	public CuentaResponse obtener(@PathVariable String codigo) {
		return cuentaMapper.aRespuesta(cuentaService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CuentaResponse abrir(@RequestBody AbrirCuentaRequest request) {
		return cuentaMapper.aRespuesta(cuentaService.abrir(request.cliente(), request.observaciones()));
	}

	@PostMapping("/{codigo}/trabajos")
	public CuentaResponse agregarTrabajos(@PathVariable String codigo, @RequestBody TrabajosRequest request) {
		return cuentaMapper.aRespuesta(cuentaService.agregarTrabajos(codigo, ventaMapper.aLineas(request.lineas()), request.autorizacion()));
	}

	@DeleteMapping("/{codigo}/trabajos/{orden}")
	public CuentaResponse quitarTrabajo(@PathVariable String codigo, @PathVariable int orden) {
		return cuentaMapper.aRespuesta(cuentaService.quitarTrabajo(codigo, orden));
	}

	@PostMapping("/{codigo}/abonos")
	public CuentaResponse abonar(@PathVariable String codigo, @RequestBody AbonoCuentaRequest request) {
		return cuentaMapper.aRespuesta(cuentaService.abonar(codigo, request.fecha(), request.observacion(),
				cuentaMapper.aMedios(request.medios())));
	}

	@PostMapping("/{codigo}/facturar")
	public CuentaResponse facturar(@PathVariable String codigo, @RequestBody FacturarCuentaRequest request) {
		return cuentaMapper.aRespuesta(cuentaService.facturar(codigo, request.vencimiento()));
	}

	@PostMapping("/{codigo}/anular")
	public CuentaResponse anular(@PathVariable String codigo, @RequestBody AnularCuentaRequest request) {
		return cuentaMapper.aRespuesta(cuentaService.anular(codigo, request.motivo()));
	}

}
