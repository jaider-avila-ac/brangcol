package co.brangcol.notificacion.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.notificacion.dto.BandejaResponse;
import co.brangcol.notificacion.dto.NotificacionResponse;
import co.brangcol.notificacion.model.Bandeja;
import co.brangcol.notificacion.model.Notificacion;

@Component
public class NotificacionMapper {

	public BandejaResponse aRespuesta(Bandeja bandeja) {
		List<NotificacionResponse> lista = new ArrayList<>();
		for (Notificacion n : bandeja.notificaciones()) {
			lista.add(new NotificacionResponse(n.codigo(), n.tipo(), n.titulo(), n.mensaje(), n.enlace(), n.leida(),
					n.creadaEn()));
		}
		return new BandejaResponse(bandeja.noLeidas(), lista);
	}

}
