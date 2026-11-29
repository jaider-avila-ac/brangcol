package co.brangcol.producto.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.producto.model.MedidaFija;
import co.brangcol.producto.model.MedidaProducto;

@Repository
public class MedidaProductoRepository {

	private final JdbcTemplate jdbc;

	public MedidaProductoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public MedidaProducto obtener(String codigo) {
		List<MedidaFija> fijas = jdbc.query("""
				select f.ancho_cm, f.alto_cm, f.precio
				from producto.medida_fija f join producto.item i on i.empresa_id = f.empresa_id and i.id = f.item_id
				where i.codigo = ?
				order by f.ancho_cm, f.alto_cm
				""", (rs, n) -> new MedidaFija(rs.getBigDecimal("ancho_cm"), rs.getBigDecimal("alto_cm"),
				rs.getBigDecimal("precio")), codigo);
		List<MedidaProducto> medidas = jdbc.query("""
				select forma_cobro, ancho_rollo_cm, valor_cm2, usa_multiplicadores,
				       case when plataforma.tiene_permiso('ventas:costo:ver') or plataforma.tiene_permiso('productos:item:gestionar')
				            then costo_promedio end as costo_promedio
				from producto.item where codigo = ?
				""", (rs, n) -> new MedidaProducto(rs.getString("forma_cobro"), rs.getBigDecimal("ancho_rollo_cm"),
				rs.getBigDecimal("valor_cm2"), rs.getBoolean("usa_multiplicadores"), fijas, rs.getBigDecimal("costo_promedio")),
				codigo);
		return medidas.isEmpty() ? null : medidas.get(0);
	}

	public int guardar(String codigo, MedidaProducto m) {
		int filas = jdbc.update("""
				update producto.item set forma_cobro = ?, ancho_rollo_cm = ?, valor_cm2 = ?, usa_multiplicadores = ?
				where codigo = ?
				""", m.formaCobro(), m.anchoRollo(), m.valorCm2(), m.usaMultiplicadores(), codigo);
		jdbc.update("delete from producto.medida_fija where item_id = (select id from producto.item where codigo = ?)",
				codigo);
		for (MedidaFija f : m.medidasFijas()) {
			jdbc.update("""
					insert into producto.medida_fija (item_id, ancho_cm, alto_cm, precio)
					values ((select id from producto.item where codigo = ?), ?, ?, ?)
					""", codigo, f.ancho(), f.alto(), f.precio());
		}
		return filas;
	}

	public String unidad(String codigo) {
		List<String> unidades = jdbc.queryForList("""
				select u.codigo_dian from producto.item i join parametro.unidad_medida u on u.id = i.unidad_base_id
				where i.codigo = ?
				""", String.class, codigo);
		return unidades.isEmpty() ? null : unidades.get(0);
	}

	public List<BigDecimal> multiplicadores() {
		return jdbc.queryForList("select unnest(multiplicadores) from plataforma.empresa_configuracion",
				BigDecimal.class);
	}

	public void guardarMultiplicadores(List<BigDecimal> multiplicadores) {
		List<String> textos = new ArrayList<>();
		for (BigDecimal m : multiplicadores) {
			textos.add(m.toPlainString());
		}
		jdbc.update("update plataforma.empresa_configuracion set multiplicadores = string_to_array(?, ',')::numeric[]",
				String.join(",", textos));
	}

	public String calcular(String json) {
		return jdbc.queryForObject("select producto.cotizar_medida(?::jsonb)::text", String.class, json);
	}

}
