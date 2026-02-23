package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Album;
import model.Avaliacao;
import model.Usuario;
import view.Conexao;

public class AvaliacaoRepository implements IAvaliacaoRepository {

    @Override
    public void adicionar(Avaliacao avaliacao) {
        String sql = "INSERT INTO avaliacao (usuario_id, album_id, nota, comentario) VALUES (?, ?, ?, ?)";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, avaliacao.getUsuario().getId());
            stmt.setInt(2, avaliacao.getAlbum().getId());
            stmt.setInt(3, avaliacao.getNota());
            stmt.setString(4, avaliacao.getComentario());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    avaliacao.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Avaliacao> listar() {
        List<Avaliacao> avaliacoes = new ArrayList<>();
        String sql = "SELECT * FROM avaliacao";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            UsuarioRepository usuarioRepository = new UsuarioRepository();
            AlbumRepository albumRepository = new AlbumRepository();

            while (rs.next()) {
                Usuario usuario = usuarioRepository.buscarPorId(rs.getInt("usuario_id"));
                Album album = albumRepository.buscarPorId(rs.getInt("album_id"));

                Avaliacao a = new Avaliacao(
                        rs.getInt("id"),
                        usuario,
                        album,
                        rs.getInt("nota"),
                        rs.getString("comentario")
                );

                avaliacoes.add(a);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return avaliacoes;
    }

    @Override
    public List<Avaliacao> listarPorAlbum(Album album) {
        List<Avaliacao> resultado = new ArrayList<>();
        String sql = "SELECT * FROM avaliacao WHERE album_id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, album.getId());

            try (ResultSet rs = stmt.executeQuery()) {

                UsuarioRepository usuarioRepository = new UsuarioRepository();

                while (rs.next()) {
                    Usuario usuario = usuarioRepository.buscarPorId(rs.getInt("usuario_id"));

                    Avaliacao a = new Avaliacao(
                            rs.getInt("id"),
                            usuario,
                            album,
                            rs.getInt("nota"),
                            rs.getString("comentario")
                    );

                    resultado.add(a);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    @Override
    public List<Avaliacao> listarPorUsuario(Usuario usuario) {
        List<Avaliacao> resultado = new ArrayList<>();
        String sql = "SELECT * FROM avaliacao WHERE usuario_id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuario.getId());

            try (ResultSet rs = stmt.executeQuery()) {

                AlbumRepository albumRepository = new AlbumRepository();

                while (rs.next()) {
                    Album album = albumRepository.buscarPorId(rs.getInt("album_id"));

                    Avaliacao a = new Avaliacao(
                            rs.getInt("id"),
                            usuario,
                            album,
                            rs.getInt("nota"),
                            rs.getString("comentario")
                    );

                    resultado.add(a);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return resultado;
    }

    @Override
    public void remover(Avaliacao avaliacao) {
        String sql = "DELETE FROM avaliacao WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, avaliacao.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}