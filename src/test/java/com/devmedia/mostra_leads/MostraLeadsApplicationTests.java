package com.devmedia.mostra_leads;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class MostraLeadsApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Test
	void contextLoads() {
	}

	@Test
	void rotaAntigaDeLeadsNaoEstaDisponivel() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(context).build();
		mvc.perform(get("/lead")).andExpect(status().isNotFound());
		mvc.perform(head("/lead")).andExpect(status().isNotFound());
	}

	@Test
	void testeDeConexaoNaoEstaDisponivel() throws Exception {
		var mvc = MockMvcBuilders.webAppContextSetup(context).build();
		mvc.perform(get("/teste-conexao")).andExpect(status().isNotFound());
		mvc.perform(head("/teste-conexao")).andExpect(status().isNotFound());
	}

}
