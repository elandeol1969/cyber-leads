package com.devmedia.mostra_leads;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

class LeadsTemplateTests {

  @Test
  void exibeContagemEDadosDosLeads() {
    Lead lead = new Lead();
    lead.id = 7;
    lead.nome = "Ana & Bia";
    lead.email = "ana@example.com";
    lead.telefone = "123456";
    lead.data_cadastro = LocalDateTime.of(2026, 9, 17, 16, 48, 37);

    String html = renderiza(List.of(lead, lead));

    assertTrue(html.contains("<strong>2</strong> leads cadastrados"));
    assertTrue(html.contains("<td>7</td>"));
    assertTrue(html.contains("<td>Ana &amp; Bia</td>"));
    assertTrue(html.contains("<td>ana@example.com</td>"));
    assertTrue(html.contains("<td>123456</td>"));
    assertTrue(html.contains("<td>17/09/2026 16:48</td>"));
    assertTrue(html.contains("href=\"/app/leads.css?v=2\""));
    assertTrue(html.contains("href=\"/app/painel\""));
    assertTrue(html.contains("action=\"/app/painel\""));
    assertTrue(html.contains("name=\"dataInicio\""));
    assertTrue(html.contains("name=\"dataFim\""));
    assertTrue(html.contains("value=\"2026-09-01\""));
    assertTrue(html.contains("value=\"2026-09-30\""));
  }

  @Test
  void exibeContagemZeroQuandoNaoHaLeads() {
    String html = renderiza(List.of());

    assertTrue(html.contains("<strong>0</strong> leads cadastrados"));
    assertFalse(html.contains("<td>"));
  }

  private String renderiza(List<Lead> leads) {
    ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
    resolver.setPrefix("templates/");
    resolver.setSuffix(".html");
    resolver.setCharacterEncoding("UTF-8");
    SpringTemplateEngine engine = new SpringTemplateEngine();
    engine.setTemplateResolver(resolver);

    MockServletContext servletContext = new MockServletContext();
    MockHttpServletRequest request = new MockHttpServletRequest(servletContext);
    request.setContextPath("/app");
    WebContext context = new WebContext(
        JakartaServletWebApplication.buildApplication(servletContext)
            .buildExchange(request, new MockHttpServletResponse()));
    context.setVariable("dadosLeads", leads);
    context.setVariable("dataInicio", LocalDate.of(2026, 9, 1));
    context.setVariable("dataFim", LocalDate.of(2026, 9, 30));
    return engine.process("painel", context);
  }
}
