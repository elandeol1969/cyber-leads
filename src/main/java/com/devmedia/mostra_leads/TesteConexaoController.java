package com.devmedia.mostra_leads;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TesteConexaoController {

    @GetMapping("/teste-conexao")
    public ResponseEntity<Void> testeConexao() {
        return ResponseEntity.notFound().build();
    }

}
