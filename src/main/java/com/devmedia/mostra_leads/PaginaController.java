package com.devmedia.mostra_leads;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PaginaController {

  private static final Logger logger = LoggerFactory.getLogger(PaginaController.class);
  private final LeadRepository repositorio;

  public PaginaController() {
    this(new LeadRepository());
  }

  PaginaController(LeadRepository repositorio) {
    this.repositorio = repositorio;
  }

  @GetMapping("/")
  public String inicio() {
    return "index";
  }

  @PostMapping("/agendamento")
  public ModelAndView cadastrar(
      @RequestParam(defaultValue = "") String nome,
      @RequestParam(defaultValue = "") String email,
      @RequestParam(defaultValue = "") String telefone,
      @RequestParam(defaultValue = "") String assunto,
      @RequestParam(defaultValue = "") String mensagem,
      RedirectAttributes redirectAttributes) {
    nome = nome.trim();
    email = email.trim();
    telefone = telefone.trim();
    mensagem = mensagem.replace("\r\n", "\n").replace("\r", "\n");

    if (assunto.length() > 48 || mensagem.length() > 256) {
      return erroFormulario(nome, email, telefone, assunto, mensagem,
          "O título deve ter no máximo 48 caracteres e a mensagem, 256.", HttpStatus.BAD_REQUEST);
    }

    assunto = assunto.trim();
    mensagem = mensagem.trim();

    if (nome.length() < 3) {
      return erroFormulario(nome, email, telefone, assunto, mensagem,
          "O nome deve ter pelo menos 3 caracteres, sem contar espaços no início ou no fim.",
          HttpStatus.BAD_REQUEST);
    }

    if (nome.length() > 100
        || email.length() > 254 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
        || telefone.length() > 25 || !telefone.matches("^[+()0-9\\s-]+$")
        || telefone.replaceAll("\\D", "").length() < 10) {
      return erroFormulario(nome, email, telefone, assunto, mensagem,
          "Informe nome, e-mail válido e telefone com DDD.", HttpStatus.BAD_REQUEST);
    }

    try {
      repositorio.cadastraLead(nome, email, telefone, assunto, mensagem);
    } catch (IllegalStateException e) {
      logger.error("Falha ao salvar a solicitação de agendamento.");
      return erroFormulario(nome, email, telefone, assunto, mensagem,
          "Não foi possível enviar sua solicitação. Tente novamente mais tarde.",
          HttpStatus.SERVICE_UNAVAILABLE);
    }

    redirectAttributes.addFlashAttribute("cadastroRealizado", true);
    return new ModelAndView("redirect:/success");
  }

  @GetMapping("/success")
  public String sucesso(Model model) {
    return model.containsAttribute("cadastroRealizado") ? "success" : "redirect:/";
  }

  private ModelAndView erroFormulario(
      String nome, String email, String telefone, String assunto, String mensagem,
      String erro, HttpStatus status) {
    ModelAndView pagina = new ModelAndView("index", status);
    pagina.addObject("nome", nome);
    pagina.addObject("email", email);
    pagina.addObject("telefone", telefone);
    pagina.addObject("assunto", assunto);
    pagina.addObject("mensagem", mensagem);
    pagina.addObject("erro", erro);
    return pagina;
  }
}
