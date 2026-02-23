package model;

import java.util.ArrayList;
import java.util.List;

public class Album {
    private int id;
    private String titulo;
    private String artista;
    private String capa; 
    private int ano;
    private List<Avaliacao> avaliacoes;

    public Album(int id, String titulo, String artista, String capa, int ano) {
        this.id = id;
        this.titulo = titulo;
        this.artista = artista;
        this.capa = capa;
        this.ano = ano;
        this.avaliacoes = new ArrayList<>();
    }

    public void adicionarAvaliacao(Avaliacao avaliacao) {
        avaliacoes.add(avaliacao);
    }

    public double getMediaNotas() {
        if (avaliacoes.isEmpty()) return 0;
        int soma = 0;
        for (Avaliacao a : avaliacoes) {
            soma += a.getNota();
        }
        return (double) soma / avaliacoes.size();
    }

    public List<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getArtista() { return artista; }
    public int getAno() { return ano; }
    public String getCaminhoCapa() { return capa; }

    public String getCaminhoCapaCompleto() {
        return "imagens/" + capa; 
    }

    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Album album = (Album) o;
        return id == album.id;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(id);
    }
}