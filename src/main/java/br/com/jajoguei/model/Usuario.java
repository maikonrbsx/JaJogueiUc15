package br.com.jajoguei.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int idUsuario;

    @Column(name = "nome", length = 100)
    private String nome;

    @Column(name = "apelido", length = 50,
            nullable = false, unique = true)
    private String apelido;

    @Column(name = "email", length = 100,
            nullable = false, unique = true)
    private String email;

    @Column(name = "senha", length = 255,
            nullable = false)
    private String senhaHash;

    @Column(name = "pais", length = 50)
    private String pais;

    @Enumerated(EnumType.STRING)
    @Column(name = "permissao", length = 20,
            nullable = false)
    private Permissao permissao;

    public Usuario() {
    }

    public Usuario(int idUsuario, String nome,
            String apelido, String email,
            String senhaHash, String pais,
            Permissao permissao) {

        this.idUsuario = idUsuario;
        this.nome = nome;
        this.apelido = apelido;
        this.email = email;
        this.senhaHash = senhaHash;
        this.pais = pais;
        this.permissao = permissao;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public Permissao getPermissao() {
        return permissao;
    }

    public void setPermissao(Permissao permissao) {
        this.permissao = permissao;
    }
}
