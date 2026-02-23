package repository;

import java.util.List;
import model.Usuario;

public interface IUsuarioRepository {

    void adicionar(Usuario usuario);
    List<Usuario> listar();
    Usuario buscarPorId(int id);
    void remover(int id);

    void seguir(int seguidorId, int seguidoId);
    void deixarDeSeguir(int seguidorId, int seguidoId);
    List<Usuario> listarSeguidores(int usuarioId);
    List<Usuario> listarSeguindo(int usuarioId);

    List<Integer> listarFavoritosIds(int usuarioId);
    void adicionarFavorito(int usuarioId, int albumId);
    void removerFavorito(int usuarioId, int albumId);

    void atualizarFotoNoBanco(int usuarioId, String caminhoFoto);
}