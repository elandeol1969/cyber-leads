package com.devmedia.mostra_leads;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

class PaginaControllerTests {

  private LeadRepository repositorio;
  private MockMvc mvc;

  @BeforeEach
  void preparaController() {
    repositorio = mock(LeadRepository.class);
    mvc = MockMvcBuilders.standaloneSetup(new PaginaController(repositorio))
        .setViewResolvers(new InternalResourceViewResolver("/WEB-INF/", ".html"))
        .build();
  }

  @Test
  void abreInicioEExigeCadastroParaConfirmacao() throws Exception {
    mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("index"));
    mvc.perform(get("/success")).andExpect(redirectedUrl("/"));
    mvc.perform(get("/success").flashAttr("cadastroRealizado", true))
        .andExpect(status().isOk()).andExpect(view().name("success"));
  }

  @Test
  void salvaAntesDeRedirecionarParaConfirmacao() throws Exception {
    mvc.perform(post("/agendamento")
            .param("nome", " Ana ").param("email", " ana@example.com ")
            .param("telefone", " (21) 99999-9999 ")
            .param("assunto", " Horário ").param("mensagem", " Olá! "))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/success"))
        .andExpect(flash().attribute("cadastroRealizado", true));
    verify(repositorio).cadastraLead("Ana", "ana@example.com", "(21) 99999-9999", "Horário", "Olá!");
  }

  @Test
  void rejeitaDadosInvalidosSemSalvar() throws Exception {
    mvc.perform(post("/agendamento").param("nome", "  ")
            .param("email", "invalido").param("telefone", "123"))
        .andExpect(status().isBadRequest())
        .andExpect(view().name("index"))
        .andExpect(model().attributeExists("erro"))
        .andExpect(model().attribute("email", "invalido"));
    verifyNoInteractions(repositorio);
  }

  @Test
  void rejeitaNomeComMenosDeTresCaracteresAposRemoverEspacos() throws Exception {
    for (String nome : new String[] {"", "A", "Ab", "  Ab  "}) {
      mvc.perform(post("/agendamento").param("nome", nome)
              .param("email", "ana@example.com").param("telefone", "21999999999"))
          .andExpect(status().isBadRequest())
          .andExpect(view().name("index"))
          .andExpect(model().attribute("nome", nome.trim()))
          .andExpect(model().attribute("erro",
              "O nome deve ter pelo menos 3 caracteres, sem contar espaços no início ou no fim."));
    }
    verifyNoInteractions(repositorio);
  }

  @Test
  void exibeErroEConservaDadosQuandoBancoFalha() throws Exception {
    doThrow(new IllegalStateException("falha")).when(repositorio)
        .cadastraLead("Ana", "ana@example.com", "21999999999", "Horário", "Olá!");

    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("assunto", "Horário").param("mensagem", "Olá!"))
        .andExpect(status().isServiceUnavailable())
        .andExpect(view().name("index"))
        .andExpect(model().attributeExists("erro"))
        .andExpect(model().attribute("nome", "Ana"))
        .andExpect(model().attribute("email", "ana@example.com"))
        .andExpect(model().attribute("telefone", "21999999999"))
        .andExpect(model().attribute("assunto", "Horário"))
        .andExpect(model().attribute("mensagem", "Olá!"));
  }

  @Test
  void aceitaCamposOpcionaisEValoresNosLimites() throws Exception {
    String assunto = "a".repeat(48);
    String mensagem = "b".repeat(256);
    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("assunto", assunto).param("mensagem", mensagem))
        .andExpect(status().is3xxRedirection());
    verify(repositorio).cadastraLead("Ana", "ana@example.com", "21999999999", assunto, mensagem);

    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999"))
        .andExpect(status().is3xxRedirection());
    verify(repositorio).cadastraLead("Ana", "ana@example.com", "21999999999", "", "");
  }

  @Test
  void rejeitaCamposAcimaDoLimiteEConservaValores() throws Exception {
    String assunto = "a".repeat(49);
    String mensagem = "b".repeat(257);
    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("assunto", assunto).param("mensagem", "Mensagem"))
        .andExpect(status().isBadRequest())
        .andExpect(model().attribute("assunto", assunto))
        .andExpect(model().attribute("mensagem", "Mensagem"))
        .andExpect(model().attributeExists("erro"));
    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("assunto", "Título").param("mensagem", mensagem))
        .andExpect(status().isBadRequest())
        .andExpect(model().attribute("assunto", "Título"))
        .andExpect(model().attribute("mensagem", mensagem))
        .andExpect(model().attributeExists("erro"));
    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("assunto", " " + "a".repeat(48)))
        .andExpect(status().isBadRequest());
    verifyNoInteractions(repositorio);
  }

  @Test
  void aceitaMensagemMultilinhaNoLimiteNormalizandoQuebrasDeLinha() throws Exception {
    String mensagem = "a".repeat(254) + "\r\nb";
    mvc.perform(post("/agendamento").param("nome", "Ana")
            .param("email", "ana@example.com").param("telefone", "21999999999")
            .param("mensagem", mensagem))
        .andExpect(status().is3xxRedirection());
    verify(repositorio).cadastraLead(
        "Ana", "ana@example.com", "21999999999", "", "a".repeat(254) + "\nb");
  }
}
