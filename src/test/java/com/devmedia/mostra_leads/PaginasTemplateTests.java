package com.devmedia.mostra_leads;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

class PaginasTemplateTests {

  @Test
  void renderizaPaginaInicialEConservaDadosEscapados() {
    WebContext contexto = contexto();
    contexto.setVariable("nome", "Ana & Bia");
    contexto.setVariable("assunto", "Corte & barba");
    contexto.setVariable("mensagem", "Olá & obrigado\nAté breve");
    contexto.setVariable("erro", "Dados inválidos");
    String html = renderiza("index", contexto);

    assertTrue(html.contains("action=\"/app/agendamento\""));
    assertTrue(html.contains("value=\"Ana &amp; Bia\""));
    assertTrue(html.contains("value=\"Corte &amp; barba\""));
    assertTrue(html.contains(">Olá &amp; obrigado\nAté breve</textarea>"));
    assertTrue(html.contains("name=\"assunto\" type=\"text\""));
    assertTrue(html.contains("minlength=\"3\""));
    assertTrue(html.contains("aria-describedby=\"nome-ajuda\""));
    assertTrue(html.contains("<textarea id=\"mensagem\" name=\"mensagem\" rows=\"1\" maxlength=\"256\""));
    assertTrue(html.contains("maxlength=\"48\""));
    assertTrue(html.contains("maxlength=\"256\""));
    assertTrue(html.contains("aria-describedby=\"assunto-limite\""));
    assertTrue(html.contains("aria-describedby=\"mensagem-limite\""));
    assertTrue(html.contains("Dados inválidos"));
    assertTrue(html.contains("src=\"/app/imagens/Card1_Rafael_Costa.avif\""));
    assertTrue(html.contains("href=\"/app/css/style.css?v=3\""));
    assertTrue(html.contains("src=\"/app/js/script.js?v=3\""));
  }

  @Test
  void renderizaPaginaInicialSemDadosDoFormulario() {
    String html = renderiza("index", contexto());

    assertTrue(html.contains("action=\"/app/agendamento\""));
    assertTrue(html.contains("Faça seu agendamento"));
    assertTrue(html.contains("<strong>Segunda a Sábado</strong><br>08h às 22h - Atendimento com hora marcada"));
    assertTrue(html.contains("Cyber Blade"));
    assertFalse(html.contains("Navalha Urbana"));
    assertTrue(html.contains("© 2026 Todos os direitos reservados: Elias Oliveira"));
    assertEquals(2, html.split("src=\"/app/imagens/tesoura.svg\"", -1).length - 1);
  }

  @Test
  void renderizaConfirmacaoComLinkParaInicio() {
    String html = renderiza("success", contexto());

    assertTrue(html.contains("Solicitação recebida!"));
    assertTrue(html.contains("Barbearia Cyber Blade."));
    assertFalse(html.contains("Navalha Urbana"));
    assertTrue(html.contains("href=\"/app/\""));
  }

  private WebContext contexto() {
    MockServletContext servletContext = new MockServletContext();
    MockHttpServletRequest request = new MockHttpServletRequest(servletContext);
    request.setContextPath("/app");
    return new WebContext(JakartaServletWebApplication.buildApplication(servletContext)
        .buildExchange(request, new MockHttpServletResponse()));
  }

  private String renderiza(String template, WebContext contexto) {
    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
    resolver.setPrefix("templates/");
    resolver.setSuffix(".html");
    resolver.setCharacterEncoding("UTF-8");
    SpringTemplateEngine engine = new SpringTemplateEngine();
    engine.setTemplateResolver(resolver);
    return engine.process(template, contexto);
  }
}
