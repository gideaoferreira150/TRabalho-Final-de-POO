package model;

import java.util.ArrayList;
import java.util.List;

public class Usuario {

    private int id;
    private String nome;
    private String email;
    private String senha;
    private List<Avaliacao> avaliacoes;

    private String caminhoFotoPerfil;
    private List<Album> albunsFavoritos;

    public Usuario(int id, String nome, String email, String senha) {

        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;

        this.avaliacoes = new ArrayList<>();
        this.albunsFavoritos = new ArrayList<>();
    }

    public Usuario(String nome, String email, String senha) {
        this(0, nome, email, senha);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public void adicionarAvaliacao(Avaliacao avaliacao) {
        avaliacoes.add(avaliacao);
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public String getCaminhoFotoPerfil() {
        return caminhoFotoPerfil;
    }

    public void setCaminhoFotoPerfil(String caminhoFotoPerfil) {
        this.caminhoFotoPerfil = caminhoFotoPerfil;
    }

    public List<Album> getAlbunsFavoritos() {
        return albunsFavoritos;
    }

    public void adicionarAlbumFavorito(Album album) {

        if (albunsFavoritos.size() >= 4)
            return;

        if (!albunsFavoritos.contains(album)) {
            albunsFavoritos.add(album);
        }
    }

    public void removerAlbumFavorito(Album album) {
        albunsFavoritos.remove(album);
    }

    @Override
    public String toString() {
        return id + " - " + nome;
    }

    public String getFotoPerfil() {
        return caminhoFotoPerfil;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.caminhoFotoPerfil = fotoPerfil;
    }
}
