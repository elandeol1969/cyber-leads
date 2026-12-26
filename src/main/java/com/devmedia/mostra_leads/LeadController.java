package com.devmedia.mostra_leads;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class LeadController {

  private final LeadRepository repositorio;

  public LeadController() {
    this(new LeadRepository());
  }

  LeadController(LeadRepository repositorio) {
    this.repositorio = repositorio;
  }

  @GetMapping("/painel")
  public ModelAndView mostraLead(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
    ModelAndView pagina = new ModelAndView("painel");
    pagina.addObject("dataInicio", dataInicio);
    pagina.addObject("dataFim", dataFim);

    if ((dataInicio != null && (dataInicio.getYear() < 1 || dataInicio.getYear() > 9999))
        || (dataFim != null && (dataFim.getYear() < 1 || dataFim.getYear() > 9999))
        || (dataInicio != null && dataFim != null && dataInicio.isAfter(dataFim))) {
      pagina.setStatus(HttpStatus.BAD_REQUEST);
      pagina.addObject("erroFiltro", "Informe datas válidas e uma data inicial anterior ou igual à final.");
      pagina.addObject("dadosLeads", List.of());
      return pagina;
    }

    pagina.addObject("dadosLeads", repositorio.listaLeads(dataInicio, dataFim));
    return pagina;
  }
}
