package co.brangcol.compras.repository;

import java.math.BigDecimal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// Escrituras de compras: todo pasa por las funciones de la base
@Repository
public class CompraRepository {

	private final JdbcTemplate jdbc;

	public CompraRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String compraJson) {
		return jdbc.queryForObject("select compras.registrar_compra(?::jsonb)", String.class, compraJson);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from compras.anular_compra_por_codigo(?, ?)", Integer.class, codigo, motivo);
	}

	public String devolver(String codigo, String motivo, String lineasJson) {
		return jdbc.queryForObject("select compras.registrar_devolucion(?, ?, ?::jsonb)", String.class, codigo, motivo,
				lineasJson);
	}

	public void usarSaldoFavor(String codigo, BigDecimal valor) {
		jdbc.queryForObject("select 1 from compras.usar_saldo_favor(?, ?)", Integer.class, codigo, valor);
	}

}
