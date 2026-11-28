package co.brangcol.empresa.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.empresa.model.Numeracion;

@Repository
public class NumeracionRepository {

	private final JdbcTemplate jdbc;

	public NumeracionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Numeracion> listar() {
		return jdbc.query("select * from numeracion.listar()", (rs, n) -> new Numeracion(rs.getString("codigo"),
				rs.getString("tipo"), rs.getString("tipo_nombre"), rs.getString("nombre"), rs.getString("prefijo"),
				rs.getLong("siguiente"), rs.getObject("digitos", Integer.class), rs.getString("ejemplo"),
				rs.getBoolean("con_resolucion"), rs.getBoolean("activa")));
	}

	public void configurar(String codigo, String cambioJson) {
		jdbc.queryForObject("select 1 from numeracion.configurar(?, ?::jsonb)", Integer.class, codigo, cambioJson);
	}

}
