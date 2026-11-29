package co.brangcol.reporte.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.DefinicionReporte;

// Ejecuta la consulta de un informe y lee cada columna segun su tipo
@Repository
public class ReporteRepository {

	private final JdbcTemplate jdbc;

	public ReporteRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Map<String, Object>> filas(DefinicionReporte definicion, LocalDate desde, LocalDate hasta) {
		Object[] parametros = definicion.conFechas() ? new Object[] { desde, hasta } : new Object[0];
		return jdbc.query(definicion.sql(), (rs, n) -> fila(rs, definicion.columnas()), parametros);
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
