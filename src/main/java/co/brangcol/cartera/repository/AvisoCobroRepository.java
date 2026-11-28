package co.brangcol.cartera.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AvisoCobroRepository {

	private final JdbcTemplate jdbc;

	public AvisoCobroRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public int revisar() {
		Integer nuevos = jdbc.queryForObject("select cartera.revisar_cobros()", Integer.class);
		return nuevos == null ? 0 : nuevos;
	}

}
