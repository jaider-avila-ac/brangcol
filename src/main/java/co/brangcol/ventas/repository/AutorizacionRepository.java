package co.brangcol.ventas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.Autorizacion;

@Repository
public class AutorizacionRepository {

	private final JdbcTemplate jdbc;

	public AutorizacionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Autorizacion autorizar(String correo, String contrasena, String ip) {
		return jdbc.queryForObject("select codigo, autorizado from ventas.autorizar_precio(?, ?, cast(? as inet))",
				(rs, n) -> new Autorizacion(rs.getString("codigo"), rs.getString("autorizado")), correo, contrasena, ip);
	}

	public void usar(String codigo) {
		jdbc.queryForObject("select 1 from ventas.usar_autorizacion(?)", Integer.class, codigo);
	}

}
