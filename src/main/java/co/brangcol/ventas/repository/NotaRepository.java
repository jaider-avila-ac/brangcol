package co.brangcol.ventas.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NotaRepository {

	private final JdbcTemplate jdbc;

	public NotaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String notaJson) {
		return jdbc.queryForObject("select ventas.registrar_nota(?::jsonb)", String.class, notaJson);
	}

}
