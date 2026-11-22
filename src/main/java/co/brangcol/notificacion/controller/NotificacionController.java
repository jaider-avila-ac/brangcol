package co.brangcol.notificacion.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.notificacion.dto.BandejaResponse;
import co.brangcol.notificacion.mapper.NotificacionMapper;
import co.brangcol.notificacion.service.NotificacionService;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

	private final NotificacionService notificacionService;

	private final NotificacionMapper notificacionMapper;

	public NotificacionController(NotificacionService notificacionService, NotificacionMapper notificacionMapper) {
		this.notificacionService = notificacionService;
		this.notificacionMapper = notificacionMapper;
	}

	@GetMapping
	public BandejaResponse bandeja() {
		return notificacionMapper.aRespuesta(notificacionService.bandeja());
	}

	@PostMapping("/leidas")
	public BandejaResponse marcarLeidas() {
		return notificacionMapper.aRespuesta(notificacionService.marcarLeidas());
	}

}
