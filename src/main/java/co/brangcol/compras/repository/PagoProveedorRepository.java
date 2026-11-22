package co.brangcol.compras.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoProveedor;

@Repository
public class PagoProveedorRepository {

	private static final String SELECT = """
			select e.codigo, e.numero, e.fecha, e.tipo, t.nombre_completo as proveedor, cd.nombre as cuenta,
			       mp.nombre as medio, e.valor, e.estado, count(*) over () as filas
			from tesoreria.comprobante_egreso e
			join tercero.tercero t on t.empresa_id = e.empresa_id and t.id = e.tercero_id
			join tesoreria.cuenta_dinero cd on cd.empresa_id = e.empresa_id and cd.id = e.cuenta_dinero_id
			join tesoreria.medio_pago mp on mp.empresa_id = e.empresa_id and mp.id = e.medio_pago_id
			where e.tipo in ('PAGO_PROVEEDOR', 'ANTICIPO_PROVEEDOR')
			""";

	private final JdbcTemplate jdbc;

	public PagoProveedorRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String pagar(String proveedor, BigDecimal valor, String cuenta, String medio, String referencia,
			String comprasJson, boolean anticipo) {
		return jdbc.queryForObject("select compras.pagar_proveedor(?, ?, ?, ?, ?, ?::jsonb, ?)", String.class,
				proveedor, valor, cuenta, medio, referencia, comprasJson, anticipo);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from compras.anular_pago_por_codigo(?, ?)", Integer.class, codigo, motivo);
	}

	public Pagina<PagoProveedor> listar(int pagina, int tamano) {
		return jdbc.query(SELECT + " order by e.id desc limit ? offset ?", new PaginaExtractor(), tamano,
				pagina * tamano);
	}

	public PagoProveedor obtener(String codigo) {
		Pagina<PagoProveedor> encontrados = jdbc.query(SELECT + " and e.codigo = ?", new PaginaExtractor(), codigo);
		return encontrados.items().isEmpty() ? null : encontrados.items().get(0);
	}

	private static final class PaginaExtractor implements ResultSetExtractor<Pagina<PagoProveedor>> {

		@Override
		public Pagina<PagoProveedor> extractData(ResultSet rs) throws SQLException {
			List<PagoProveedor> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(new PagoProveedor(rs.getString("codigo"), rs.getString("numero"),
						rs.getObject("fecha", LocalDate.class), rs.getString("tipo"), rs.getString("proveedor"),
						rs.getString("cuenta"), rs.getString("medio"), rs.getBigDecimal("valor"),
						rs.getString("estado")));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
