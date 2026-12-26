package com.devmedia.mostra_leads;

import java.time.LocalDateTime;

public class Lead {
    int id;
    String nome;
    String email;
    String telefone;
    LocalDateTime data_cadastro;

     public int getId() {
        return id;
    }
    
    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    public LocalDateTime getData_cadastro() {
        return data_cadastro;
    }   

}

