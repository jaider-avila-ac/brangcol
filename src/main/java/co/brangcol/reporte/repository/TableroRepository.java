package co.brangcol.reporte.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.reporte.model.EstadoFinanciero;
import co.brangcol.reporte.model.GastoCategoria;
import co.brangcol.reporte.model.ProductoVendido;
import co.brangcol.reporte.model.PuntoMes;
import co.brangcol.reporte.model.PuntoSemana;

@Repository
public class TableroRepository {

	private static final int SEMANAS = 8;

	private static final int MESES = 6;

	private static final int PRODUCTOS = 5;

	private final JdbcTemplate jdbc;

	public TableroRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public BigDecimal[] ventasDe(LocalDate dia) {
		return jdbc.queryForObject("""
				select coalesce(sum(total), 0) as total, count(*) filter (where es_factura) as documentos
				from reportes.ventas_documentos(?, ?)
				""", (rs, n) -> new BigDecimal[] { rs.getBigDecimal("total"), rs.getBigDecimal("documentos") }, dia, dia);
	}

	public BigDecimal[] mes(LocalDate desde, LocalDate hasta) {
		return jdbc.queryForObject("""
				select r.facturado, r.cobrado,
				       (select coalesce(sum(total), 0) from reportes.gastos_por_concepto(?, ?)) as gastado,
				       reportes.perdida_desperdicio(?, ?) as desperdicio
				from reportes.resumen_periodo(?, ?) r
				""", (rs, n) -> new BigDecimal[] { rs.getBigDecimal("facturado"), rs.getBigDecimal("cobrado"),
				rs.getBigDecimal("gastado"), rs.getBigDecimal("desperdicio") }, desde, hasta, desde, hasta, desde, hasta);
	}

	public EstadoFinanciero estado() {
		return jdbc.queryForObject("select * from reportes.estado_financiero()",
				(rs, n) -> new EstadoFinanciero(rs.getBigDecimal("dinero"), rs.getBigDecimal("nos_deben"),
						rs.getBigDecimal("vencido"), rs.getBigDecimal("debemos"), rs.getBigDecimal("inventario"),
						rs.getBigDecimal("anticipos_clientes"), rs.getLong("por_agotarse")));
	}

	public List<PuntoSemana> semanas() {
		return jdbc.query("select semana, total, documentos from reportes.ventas_por_semana(?)",
				(rs, n) -> new PuntoSemana(rs.getObject("semana", LocalDate.class), rs.getBigDecimal("total"),
						rs.getLong("documentos")),
				SEMANAS);
	}

	public List<PuntoMes> meses() {
		return jdbc.query("select mes, ventas, gastos from reportes.ventas_y_gastos_por_mes(?)",
				(rs, n) -> new PuntoMes(rs.getObject("mes", LocalDate.class), rs.getBigDecimal("ventas"),
						rs.getBigDecimal("gastos")),
				MESES);
	}

	public List<GastoCategoria> gastos(LocalDate desde, LocalDate hasta) {
		return jdbc.query("""
				select categoria, sum(total) as total from reportes.gastos_por_concepto(?, ?)
				group by categoria order by 2 desc
				""", (rs, n) -> new GastoCategoria(rs.getString("categoria"), rs.getBigDecimal("total")), desde, hasta);
	}

	public List<ProductoVendido> productos(LocalDate desde, LocalDate hasta) {
		return jdbc.query("select producto, unidad, cantidad, ventas from reportes.productos_mas_vendidos(?, ?, ?)",
				(rs, n) -> new ProductoVendido(rs.getString("producto"), rs.getString("unidad"),
						rs.getBigDecimal("cantidad"), rs.getBigDecimal("ventas")),
				desde, hasta, PRODUCTOS);
	}

}
