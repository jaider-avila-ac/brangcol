package co.brangcol.reporte.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.DefinicionReporte;

// Ejecuta la consulta de un informe: una pagina de filas (o todas), cuantas son y sus totales.
// El conteo y los totales se calculan en la base sobre la misma consulta del informe.
@Repository
public class ReporteRepository {

	private final JdbcTemplate jdbc;

	public ReporteRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// tamano 0: todas las filas (PDF y Excel)
	public List<Map<String, Object>> filas(DefinicionReporte definicion, LocalDate desde, LocalDate hasta, int pagina, int tamano) {
		List<Object> parametros = parametros(definicion, desde, hasta);
		String sql = definicion.sql();
		if (tamano > 0) {
			sql = sql.stripTrailing() + "\nlimit ? offset ?";
			parametros.add(tamano);
			parametros.add((long) pagina * tamano);
		}
		return jdbc.query(sql, (rs, n) -> fila(rs, definicion.columnas()), parametros.toArray());
	}

	public long contar(DefinicionReporte definicion, LocalDate desde, LocalDate hasta) {
		Long total = jdbc.queryForObject("select count(*) from (" + definicion.sql() + ") r", Long.class,
				parametros(definicion, desde, hasta).toArray());
		return total == null ? 0 : total;
	}

	// Suma de las columnas dadas sobre todas las filas del informe, no solo la pagina
	public Map<String, Object> totales(DefinicionReporte definicion, LocalDate desde, LocalDate hasta, List<Columna> columnas) {
		List<String> sumas = new ArrayList<>();
		for (Columna c : columnas) {
			sumas.add("coalesce(sum(r." + c.clave() + "), 0) as " + c.clave());
		}
		return jdbc.queryForObject("select " + String.join(", ", sumas) + " from (" + definicion.sql() + ") r", (rs, n) -> {
			Map<String, Object> totales = new LinkedHashMap<>();
			for (Columna c : columnas) {
				BigDecimal valor = rs.getBigDecimal(c.clave());
				totales.put(c.clave(), valor);
			}
			return totales;
		}, parametros(definicion, desde, hasta).toArray());
	}

	private List<Object> parametros(DefinicionReporte definicion, LocalDate desde, LocalDate hasta) {
		List<Object> parametros = new ArrayList<>();
		if (definicion.conFechas()) {
			parametros.add(desde);
			parametros.add(hasta);
		}
		return parametros;
	}

	private Map<String, Object> fila(ResultSet rs, List<Columna> columnas) throws SQLException {
		Map<String, Object> fila = new LinkedHashMap<>();
		for (Columna c : columnas) {
			switch (c.tipo()) {
				case "FECHA" -> fila.put(c.clave(), rs.getObject(c.clave(), LocalDate.class));
				case "DINERO", "CANTIDAD", "PRECIO", "PORCENTAJE" -> fila.put(c.clave(), rs.getBigDecimal(c.clave()));
				case "ENTERO" -> fila.put(c.clave(), rs.getLong(c.clave()));
				default -> fila.put(c.clave(), rs.getString(c.clave()));
			}
		}
		return fila;
	}

}
