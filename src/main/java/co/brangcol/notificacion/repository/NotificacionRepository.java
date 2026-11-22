package co.brangcol.notificacion.repository;

import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.notificacion.model.Notificacion;

// Cada persona ve y marca solo sus propias notificaciones
@Repository
public class NotificacionRepository {

	private static final int MAXIMO = 20;

	private final JdbcTemplate jdbc;

	public NotificacionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Notificacion> recientes() {
		return jdbc.query("""
				select codigo, tipo, titulo, mensaje, enlace, leida_en is not null as leida, creado_en
				from transversal.notificacion
				where persona_id = nucleo.persona_actual()
				order by creado_en desc, id desc
				limit ?
				""", (rs, n) -> new Notificacion(rs.getString("codigo"), rs.getString("tipo"), rs.getString("titulo"),
				rs.getString("mensaje"), rs.getString("enlace"), rs.getBoolean("leida"),
				rs.getObject("creado_en", OffsetDateTime.class)), MAXIMO);
	}

	public long noLeidas() {
		Long total = jdbc.queryForObject(
				"select count(*) from transversal.notificacion where persona_id = nucleo.persona_actual() and leida_en is null",
				Long.class);
		return total == null ? 0 : total;
	}

	public void marcarLeidas() {
		jdbc.update(
				"update transversal.notificacion set leida_en = now() where persona_id = nucleo.persona_actual() and leida_en is null");
	}

}
