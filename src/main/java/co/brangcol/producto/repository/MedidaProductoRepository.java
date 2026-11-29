package co.brangcol.producto.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.producto.model.MedidaProducto;

@Repository
public class MedidaProductoRepository {

	private final JdbcTemplate jdbc;

	public MedidaProductoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public MedidaProducto obtener(String codigo) {
		List<MedidaProducto> medidas = jdbc.query("""
				select forma_cobro, ancho_fijo_cm, valor_cm2, valor_cm2_minimo, factores_precio,
				       case when plataforma.tiene_permiso('ventas:costo:ver') or plataforma.tiene_permiso('productos:item:gestionar')
				            then costo_promedio end as costo_promedio
				from producto.item where codigo = ?
				""", (rs, n) -> new MedidaProducto(rs.getString("forma_cobro"), rs.getBigDecimal("ancho_fijo_cm"),
				rs.getBigDecimal("valor_cm2"), rs.getBigDecimal("valor_cm2_minimo"), lista((Object[]) rs.getArray("factores_precio").getArray()),
				rs.getBigDecimal("costo_promedio")),
				codigo);
		return medidas.isEmpty() ? null : medidas.get(0);
	}

	public int guardar(String codigo, MedidaProducto m) {
		return jdbc.update("""
				update producto.item set forma_cobro = ?, ancho_fijo_cm = ?, valor_cm2 = ?, valor_cm2_minimo = ?,
				       factores_precio = string_to_array(?, ',')::numeric[]
				where codigo = ?
				""", m.formaCobro(), m.anchoFijo(), m.valorCm2(), m.valorCm2Minimo(), texto(m.factoresPrecio()), codigo);
	}

	public String unidad(String codigo) {
		List<String> unidades = jdbc.queryForList("""
				select u.codigo_dian from producto.item i join parametro.unidad_medida u on u.id = i.unidad_base_id
				where i.codigo = ?
				""", String.class, codigo);
		return unidades.isEmpty() ? null : unidades.get(0);
	}

	private static List<BigDecimal> lista(Object[] valores) {
		List<BigDecimal> lista = new ArrayList<>();
		for (Object v : valores) {
			lista.add(((BigDecimal) v).stripTrailingZeros());
		}
		return lista;
	}

	private static String texto(List<BigDecimal> factoresPrecio) {
		List<String> textos = new ArrayList<>();
		for (BigDecimal m : factoresPrecio) {
			textos.add(m.toPlainString());
		}
		return String.join(",", textos);
	}

	public String calcular(String json) {
		return jdbc.queryForObject("select producto.cotizar_medida(?::jsonb)::text", String.class, json);
	}

}
