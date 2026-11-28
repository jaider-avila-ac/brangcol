package co.brangcol.tesoreria.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.LineaFlujo;
import co.brangcol.tesoreria.model.ResumenPeriodo;

@Repository
public class FlujoCajaRepository {

	private final JdbcTemplate jdbc;

	public FlujoCajaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public BigDecimal saldoAntes(LocalDate fecha) {
		return jdbc.queryForObject("select tesoreria.saldo_total_antes(?)", BigDecimal.class, fecha);
	}

	public List<LineaFlujo> lineas(LocalDate desde, LocalDate hasta) {
		return jdbc.query("select sentido, categoria, concepto, valor from tesoreria.flujo_caja(?, ?)",
				(rs, n) -> new LineaFlujo(rs.getString("sentido"), rs.getString("categoria"), rs.getString("concepto"),
						rs.getBigDecimal("valor")),
				desde, hasta);
	}

	public ResumenPeriodo resumen(LocalDate desde, LocalDate hasta) {
		return jdbc.queryForObject("select * from reportes.resumen_periodo(?, ?)",
				(rs, n) -> new ResumenPeriodo(rs.getBigDecimal("facturado"), rs.getBigDecimal("cobrado"),
						rs.getBigDecimal("por_cobrar"), rs.getBigDecimal("comprado"), rs.getBigDecimal("pagado"),
						rs.getBigDecimal("por_pagar")),
				desde, hasta);
	}

}
