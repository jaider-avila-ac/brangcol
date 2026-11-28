package co.brangcol.notificacion.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.cartera.service.AvisoCobroService;
import co.brangcol.notificacion.model.Bandeja;
import co.brangcol.notificacion.repository.NotificacionRepository;
import co.brangcol.notificacion.service.NotificacionService;

@Service
public class NotificacionServiceImpl implements NotificacionService {

	private final NotificacionRepository notificacionRepository;

	private final AvisoCobroService avisoCobroService;

	public NotificacionServiceImpl(NotificacionRepository notificacionRepository, AvisoCobroService avisoCobroService) {
		this.notificacionRepository = notificacionRepository;
		this.avisoCobroService = avisoCobroService;
	}

	// Antes de mostrar la bandeja se revisan las facturas que llevan mas de 30 dias sin pagos
	@Override
	@Transactional
	public Bandeja bandeja() {
		avisoCobroService.revisar();
		return new Bandeja(notificacionRepository.noLeidas(), notificacionRepository.recientes());
	}

	@Override
	@Transactional
	public Bandeja marcarLeidas() {
		notificacionRepository.marcarLeidas();
		return new Bandeja(0, notificacionRepository.recientes());
	}

}
