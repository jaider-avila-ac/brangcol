package co.brangcol.notificacion.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.notificacion.model.Bandeja;
import co.brangcol.notificacion.repository.NotificacionRepository;
import co.brangcol.notificacion.service.NotificacionService;

@Service
public class NotificacionServiceImpl implements NotificacionService {

	private final NotificacionRepository notificacionRepository;

	public NotificacionServiceImpl(NotificacionRepository notificacionRepository) {
		this.notificacionRepository = notificacionRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Bandeja bandeja() {
		return new Bandeja(notificacionRepository.noLeidas(), notificacionRepository.recientes());
	}

	@Override
	@Transactional
	public Bandeja marcarLeidas() {
		notificacionRepository.marcarLeidas();
		return new Bandeja(0, notificacionRepository.recientes());
	}

}
