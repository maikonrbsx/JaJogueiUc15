package br.com.jajoguei.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "comentario")
public class Comentario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT no MySQL
    @Column(name = "id")
    private int idComentario;
    
    @Column(name = "texto", columnDefinition = "TEXT", nullable = false)
    private String textoComentario;
    
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false) 
    private Usuario usuario; 
    
    @ManyToOne
    @JoinColumn(name = "jogo_id", nullable = false) 
    private Jogo jogo;       


    public Comentario() {}


    public Comentario(int idComentario, String textoComentario, Usuario usuario, Jogo jogo) {
        this.idComentario = idComentario;
        this.textoComentario = textoComentario;
        this.usuario = usuario;
        this.jogo = jogo;
    }

    public int getIdComentario() {
        return idComentario;
    }

    public void setIdComentario(int idComentario) {
        this.idComentario = idComentario;
    }

    public String getTextoComentario() {
        return textoComentario;
    }

    public void setTextoComentario(String textoComentario) {
        this.textoComentario = textoComentario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Jogo getJogo() {
        return jogo;
    }

    public void setJogo(Jogo jogo) {
        this.jogo = jogo;
    }
    
    
}
