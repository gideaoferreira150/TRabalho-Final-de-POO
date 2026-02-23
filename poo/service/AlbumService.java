package service;

import java.util.List;

import model.Album;
import repository.AlbumRepository;

public class AlbumService {

    private AlbumRepository repository;

    public AlbumService(AlbumRepository repository) {
        this.repository = repository;
    }

    public Album criarAlbum(String titulo, String artista, String capa, int ano) {

        Album album = new Album(0, titulo, artista, capa, ano);
        repository.adicionar(album);

        return album;
    }

    public List<Album> listarAlbuns() {
        return repository.listar();
    }

    public Album buscarAlbum(int id) {
        return repository.buscarPorId(id);
    }

    public boolean removerAlbum(int id) {

        Album album = repository.buscarPorId(id);

        if (album == null)
            return false;

        repository.remover(id);
        return true;
    }

    public List<Album> buscarTituloOuArtista(String termo) {
        return repository.buscarPorTituloOuArtista(termo);
    }

    public List<Album> lerUltimos(int quantidade) {
        return repository.listarUltimos(quantidade);
    }

    public List<Album> listarMaisBemAvaliados(int limite) {
        return repository.listarMaisBemAvaliados(limite);
    }
}