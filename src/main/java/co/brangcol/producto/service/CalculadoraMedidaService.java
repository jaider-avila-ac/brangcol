package co.brangcol.producto.service;

import co.brangcol.producto.model.CalculoMedida;
import tools.jackson.databind.JsonNode;

public interface CalculadoraMedidaService {

	JsonNode calcular(CalculoMedida calculo);

}
