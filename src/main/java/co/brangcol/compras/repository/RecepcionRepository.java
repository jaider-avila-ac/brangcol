package co.brangcol.compras.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Recepcion de mercancia: entra a la bodega por las funciones de la base
@Repository
public class RecepcionRepository {

	private final JdbcTemplate jdbc;

	public RecepcionRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String recibir(String compra, String json) {
		return jdbc.queryForObject("select compras.recibir_compra(?, ?::jsonb)", String.class, compra, json);
	}

	public void anular(String recepcion, String motivo) {
		jdbc.queryForObject("select 1 from compras.anular_recepcion(?, ?)", Integer.class, recepcion, motivo);
	}

	public String compraDe(String recepcion) {
		return jdbc.queryForObject("""
				select c.codigo from compras.recepcion r join compras.compra c on c.empresa_id = r.empresa_id and c.id = r.compra_id
				where r.codigo = ?
				""", String.class, recepcion);
	}

}
