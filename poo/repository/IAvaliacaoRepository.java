package repository;

import java.util.List;
import model.Avaliacao;
import model.Album;
import model.Usuario;

public interface IAvaliacaoRepository {

    void adicionar(Avaliacao avaliacao);

    List<Avaliacao> listar();

    List<Avaliacao> listarPorAlbum(Album album);

    List<Avaliacao> listarPorUsuario(Usuario usuario);

    void remover(Avaliacao avaliacao);
}