package br.com.jajoguei.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "jogo")
public class Jogo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "id")
    private int idJogo;
    
    @Column(name = "nome", length = 100, nullable = false, unique = true)
    private String nomeDoJogo;
    
    @Column(name = "genero", length = 100, nullable = false)
    private String genero;
    
    @Column(name = "descricao", columnDefinition = "TEXT", nullable = false) 
    private String descricao;
    
    @Column(name = "estudio", length = 100)
    private String estudio;
    
    @Column(name = "plataformas", length = 150, nullable = false)
    private String plataformas; 

    public Jogo() {}

    public Jogo(int idJogo, String nomeDoJogo, String genero, String descricao, String estudio, String plataformas) {
        this.idJogo = idJogo;
        this.nomeDoJogo = nomeDoJogo;
        this.genero = genero;
        this.descricao = descricao;
        this.estudio = estudio;
        this.plataformas = plataformas;
    }

    public int getIdJogo() {
        return idJogo;
    }

    public void setIdJogo(int idJogo) {
        this.idJogo = idJogo;
    }

    public String getNomeDoJogo() {
        return nomeDoJogo;
    }

    public void setNomeDoJogo(String nomeDoJogo) {
        this.nomeDoJogo = nomeDoJogo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getEstudio() {
        return estudio;
    }

    public void setEstudio(String estudio) {
        this.estudio = estudio;
    }

    public String getPlataformas() {
        return plataformas;
    }

    public void setPlataformas(String plataformas) {
        this.plataformas = plataformas;
    }
    
    
    
}
