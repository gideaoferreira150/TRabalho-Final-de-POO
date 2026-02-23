package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Album;
import view.Conexao;

public class AlbumRepository implements IAlbumRepository {

    @Override
    public void adicionar(Album album) {
        String sql = "INSERT INTO albums (titulo, artista, capa, ano) VALUES (?, ?, ?, ?)";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, album.getTitulo());
            stmt.setString(2, album.getArtista());
            stmt.setString(3, album.getCaminhoCapa());
            stmt.setInt(4, album.getAno());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    album.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Album> listar() {
        List<Album> albuns = new ArrayList<>();
        String sql = "SELECT * FROM albums";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Album album = new Album(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("artista"),
                        rs.getString("capa"),
                        rs.getInt("ano")
                );
                albuns.add(album);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return albuns;
    }

    @Override
    public Album buscarPorId(int id) {
        Album album = null;
        String sql = "SELECT * FROM albums WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    album = new Album(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("artista"),
                            rs.getString("capa"),
                            rs.getInt("ano")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return album;
    }

    @Override
    public void remover(int id) {
        String sql = "DELETE FROM albums WHERE id = ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Album> buscarPorTituloOuArtista(String termo) {
        List<Album> albuns = new ArrayList<>();
        String sql = "SELECT * FROM albums WHERE LOWER(titulo) LIKE ? OR LOWER(artista) LIKE ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String filtro = "%" + termo.toLowerCase() + "%";
            stmt.setString(1, filtro);
            stmt.setString(2, filtro);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Album album = new Album(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("artista"),
                            rs.getString("capa"),
                            rs.getInt("ano")
                    );
                    albuns.add(album);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return albuns;
    }

    @Override
    public List<Album> listarUltimos(int quantidade) {
        List<Album> albuns = new ArrayList<>();
        String sql = "SELECT * FROM albums ORDER BY id DESC LIMIT ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidade);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Album album = new Album(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("artista"),
                            rs.getString("capa"),
                            rs.getInt("ano")
                    );
                    albuns.add(album);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return albuns;
    }

    @Override
    public List<Album> listarMaisBemAvaliados(int limite) {
        List<Album> albuns = new ArrayList<>();
        String sql =
                "SELECT a.id, a.titulo, a.artista, a.capa, a.ano " +
                "FROM albums a " +
                "LEFT JOIN avaliacao av ON av.album_id = a.id " +
                "GROUP BY a.id, a.titulo, a.artista, a.capa, a.ano " +
                "ORDER BY AVG(av.nota) DESC " +
                "LIMIT ?";

        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limite);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Album album = new Album(
                            rs.getInt("id"),
                            rs.getString("titulo"),
                            rs.getString("artista"),
                            rs.getString("capa"),
                            rs.getInt("ano")
                    );
                    albuns.add(album);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return albuns;
    }
}