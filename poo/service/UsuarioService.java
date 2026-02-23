package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import model.Album;
import model.Usuario;
import repository.UsuarioRepository;
import view.Conexao;

public class UsuarioService {

    private UsuarioRepository repository;
    private Usuario usuarioAtivo;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario criarUsuario(String nome, String email, String senha) {
        Usuario usuario = new Usuario(0, nome, email, senha);
        repository.adicionar(usuario);
        usuarioAtivo = usuario;
        return usuario;
    }

    public boolean login(String email, String senha) {
        List<Usuario> usuarios = repository.listar();

        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getSenha().equals(senha)) {
                usuarioAtivo = u;
                carregarFavoritosDoBanco(u);
                return true;
            }
        }
        return false;
    }

    public void logout() {
        usuarioAtivo = null;
    }

    public Usuario getUsuarioAtivo() {
        return usuarioAtivo;
    }

    public List<Usuario> listarUsuarios() {
        return repository.listar();
    }

    public Usuario buscarUsuario(int id) {
        return repository.buscarPorId(id);
    }

    public List<Usuario> buscarPorNome(String nome) {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : repository.listar()) {
            if (u.getNome().toLowerCase().contains(nome.toLowerCase())) {
                resultado.add(u);
            }
        }
        return resultado;
    }

    public void seguirUsuario(Usuario alvo) {
        if (usuarioAtivo == null || alvo == null) return;
        repository.seguir(usuarioAtivo.getId(), alvo.getId());
    }

    public void deixarDeSeguirUsuario(Usuario alvo) {
        if (usuarioAtivo == null || alvo == null) return;
        repository.deixarDeSeguir(usuarioAtivo.getId(), alvo.getId());
    }

    public List<Usuario> listarSeguidores(Usuario usuario) {
        return repository.listarSeguidores(usuario.getId());
    }

    public List<Usuario> listarSeguindo(Usuario usuario) {
        return repository.listarSeguindo(usuario.getId());
    }

    public void alternarFavorito(Album album) {
        if (usuarioAtivo == null || album == null) return;

        if (usuarioAtivo.getAlbunsFavoritos().contains(album)) {
            removerFavorito(album);
        } else {
            adicionarFavorito(album);
        }
    }

    private void adicionarFavorito(Album album) {
    if (usuarioAtivo.getAlbunsFavoritos().size() >= 4) {
        JOptionPane.showMessageDialog(null, 
            "Você já atingiu o limite de 4 favoritos! Remova um para adicionar este.", 
            "Limite Atingido", 
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    String sql = "INSERT INTO favoritos (usuario_id, album_id) VALUES (?, ?)";
    try (Connection conn = Conexao.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setInt(1, usuarioAtivo.getId());
        stmt.setInt(2, album.getId());
        stmt.executeUpdate();
        
        usuarioAtivo.adicionarAlbumFavorito(album);
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    private void removerFavorito(Album album) {
        String sql = "DELETE FROM favoritos WHERE usuario_id = ? AND album_id = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, usuarioAtivo.getId());
            stmt.setInt(2, album.getId());
            stmt.executeUpdate();
            
            usuarioAtivo.removerAlbumFavorito(album);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void carregarFavoritosDoBanco(Usuario u) {
        u.getAlbunsFavoritos().clear();
        
        String sql = "SELECT a.* FROM albums a INNER JOIN favoritos f ON a.id = f.album_id WHERE f.usuario_id = ?";
        try (Connection conn = Conexao.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, u.getId());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Album album = new Album(
                    rs.getInt("id"), 
                    rs.getString("titulo"), 
                    rs.getString("artista"), 
                    rs.getString("capa"), 
                    rs.getInt("ano")
                );
                u.adicionarAlbumFavorito(album);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void atualizarFotoPerfil(String novoCaminho) {
    if (usuarioAtivo != null) {
        repository.atualizarFotoNoBanco(usuarioAtivo.getId(), novoCaminho);
        
        this.usuarioAtivo.setFotoPerfil(novoCaminho);
        
        System.out.println("Foto do usuário " + usuarioAtivo.getNome() + " atualizada.");
    }
}
}