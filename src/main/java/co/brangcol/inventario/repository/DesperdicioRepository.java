package co.brangcol.inventario.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.inventario.model.Desperdicio;

@Repository
public class DesperdicioRepository {

	private static final String CONSULTA = """
			select d.codigo, d.fecha, i.nombre as material, u.nombre as unidad, d.cantidad_base, d.cantidad_escrita,
			       d.unidad_escrita, d.costo_total, d.motivo, d.estado,
			       b.nombre as bodega, d.causa, d.porcentaje, f.numero_completo as venta, fl.descripcion as trabajo
			from inventario.desperdicio d
			join producto.item i on i.empresa_id = d.empresa_id and i.id = d.item_id
			join parametro.unidad_medida u on u.id = i.unidad_base_id
			join inventario.bodega b on b.empresa_id = d.empresa_id and b.id = d.bodega_id
			left join ventas.factura_linea fl on fl.empresa_id = d.empresa_id and fl.id = d.factura_linea_id
			left join ventas.factura f on f.empresa_id = fl.empresa_id and f.id = fl.factura_id
			""";

	private final JdbcTemplate jdbc;

	public DesperdicioRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public String registrar(String json) {
		return jdbc.queryForObject("select inventario.registrar_desperdicio(?::jsonb)", String.class, json);
	}

	public void anular(String codigo, String motivo) {
		jdbc.queryForObject("select 1 from inventario.anular_desperdicio(?, ?)", Integer.class, codigo, motivo);
	}

	public List<Desperdicio> listar(LocalDate desde, LocalDate hasta) {
		return jdbc.query(CONSULTA + """
				where d.fecha between ? and ?
				order by d.fecha desc, d.id desc
				limit 500
				""", (rs, n) -> leer(rs), desde, hasta);
	}

	public Desperdicio obtener(String codigo) {
		List<Desperdicio> lista = jdbc.query(CONSULTA + " where d.codigo = ?", (rs, n) -> leer(rs), codigo);
		return lista.isEmpty() ? null : lista.get(0);
	}

	private static Desperdicio leer(ResultSet rs) throws SQLException {
		return new Desperdicio(rs.getString("codigo"), rs.getObject("fecha", LocalDate.class), rs.getString("material"),
				rs.getString("unidad"), rs.getBigDecimal("cantidad_base"), rs.getBigDecimal("cantidad_escrita"),
				rs.getString("unidad_escrita"), rs.getBigDecimal("costo_total"), rs.getString("motivo"),
				rs.getString("estado"), rs.getString("bodega"), rs.getString("causa"), rs.getBigDecimal("porcentaje"),
				rs.getString("venta"), rs.getString("trabajo"));
	}

}
