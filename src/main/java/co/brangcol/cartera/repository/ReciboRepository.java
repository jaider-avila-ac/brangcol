package co.brangcol.cartera.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Escrituras de cartera: todo pasa por las funciones de la base
@Repository
public class ReciboRepository {

	private final JdbcTemplate jdbc;

	public ReciboRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String reciboJson) {
		return jdbc.queryForObject("select cartera.registrar_recibo(?::jsonb)", String.class, reciboJson);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from cartera.anular_recibo(?, ?)", Integer.class, codigo, motivo);
	}

}
