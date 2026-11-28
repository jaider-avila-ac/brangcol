package co.brangcol.cartera.repository;

import java.math.BigDecimal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SaldoFavorRepository {

	private final JdbcTemplate jdbc;

	public SaldoFavorRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public void usar(String cliente, String factura, BigDecimal valor) {
		jdbc.queryForObject("select 1 from cartera.usar_saldo_favor(?, ?, ?)", Integer.class, cliente, factura, valor);
	}

	public String devolver(String cliente, BigDecimal valor, String cuenta, String medio) {
		return jdbc.queryForObject("select cartera.devolver_saldo(?, ?, ?, ?)", String.class, cliente, valor, cuenta, medio);
	}

}
