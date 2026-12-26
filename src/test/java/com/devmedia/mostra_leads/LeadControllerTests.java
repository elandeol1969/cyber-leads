package com.devmedia.mostra_leads;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

class LeadControllerTests {

  private LeadRepository repositorio;
  private MockMvc mvc;

  @BeforeEach
  void preparaController() {
    repositorio = mock(LeadRepository.class);
    mvc = MockMvcBuilders.standaloneSetup(new LeadController(repositorio))
        .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/", ".html"))
        .build();
  }

  @Test
  void exibeLeadsNoPainelPublico() throws Exception {
    Lead lead = new Lead();
    lead.nome = "Ana";
    ArrayList<Lead> leads = new ArrayList<>();
    leads.add(lead);
    when(repositorio.listaLeads(null, null)).thenReturn(leads);

    mvc.perform(get("/painel"))
        .andExpect(status().isOk())
        .andExpect(view().name("painel"))
        .andExpect(model().attribute("dadosLeads", leads));
    verify(repositorio).listaLeads(null, null);
  }

  @Test
  void aceitaHeadNoPainel() throws Exception {
    when(repositorio.listaLeads(null, null)).thenReturn(new ArrayList<>());
    mvc.perform(head("/painel"))
        .andExpect(status().isOk())
        .andExpect(view().name("painel"));
  }

  @Test
  void filtraComDatasInclusivasEConservaValores() throws Exception {
    LocalDate inicio = LocalDate.of(2026, 12, 15);
    LocalDate fim = LocalDate.of(2026, 12, 16);
    ArrayList<Lead> leads = new ArrayList<>();
    when(repositorio.listaLeads(inicio, fim)).thenReturn(leads);

    mvc.perform(get("/painel").param("dataInicio", "2026-12-15").param("dataFim", "2026-12-16"))
        .andExpect(status().isOk())
        .andExpect(model().attribute("dataInicio", inicio))
        .andExpect(model().attribute("dataFim", fim))
        .andExpect(model().attribute("dadosLeads", leads));
    verify(repositorio).listaLeads(inicio, fim);
  }

  @Test
  void aceitaApenasUmaDataOuCamposVazios() throws Exception {
    LocalDate inicio = LocalDate.of(2026, 12, 15);
    LocalDate fim = LocalDate.of(2026, 12, 16);
    when(repositorio.listaLeads(inicio, null)).thenReturn(new ArrayList<>());
    when(repositorio.listaLeads(null, fim)).thenReturn(new ArrayList<>());
    when(repositorio.listaLeads(null, null)).thenReturn(new ArrayList<>());

    mvc.perform(get("/painel").param("dataInicio", "2026-12-15")).andExpect(status().isOk());
    mvc.perform(get("/painel").param("dataFim", "2026-12-16")).andExpect(status().isOk());
    mvc.perform(get("/painel").param("dataInicio", "").param("dataFim", "")).andExpect(status().isOk());
    verify(repositorio).listaLeads(inicio, null);
    verify(repositorio).listaLeads(null, fim);
    verify(repositorio).listaLeads(null, null);
  }

  @Test
  void rejeitaPeriodoInvertidoOuDataInvalida() throws Exception {
    mvc.perform(get("/painel").param("dataInicio", "2026-12-16").param("dataFim", "2026-12-15"))
        .andExpect(status().isBadRequest())
        .andExpect(view().name("painel"))
        .andExpect(model().attributeExists("erroFiltro"));
    mvc.perform(get("/painel").param("dataInicio", "2026-02-30"))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(repositorio);
  }
}
