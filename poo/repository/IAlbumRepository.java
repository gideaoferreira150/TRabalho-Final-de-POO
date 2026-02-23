package repository;

import java.util.List;
import model.Album;

public interface IAlbumRepository {

    void adicionar(Album album);

    List<Album> listar();

    Album buscarPorId(int id);

    void remover(int id);

    List<Album> buscarPorTituloOuArtista(String termo);

    List<Album> listarUltimos(int quantidade);

    List<Album> listarMaisBemAvaliados(int limite);
}
