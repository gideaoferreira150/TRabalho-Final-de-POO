package service;

import java.util.List;

import javax.swing.JOptionPane;

import model.Album;
import model.Avaliacao;
import model.Usuario;
import repository.AvaliacaoRepository;

public class AvaliacaoService {

    private AvaliacaoRepository repository;
    private UsuarioService usuarioService;

    public AvaliacaoService(AvaliacaoRepository repository,
                            UsuarioService usuarioService) {

        this.repository = repository;
        this.usuarioService = usuarioService;
    }

    public void criarAvaliacao(Album album, int nota, String comentario) {

        Usuario usuarioAtivo = usuarioService.getUsuarioAtivo();

        if (usuarioAtivo == null) {
            JOptionPane.showMessageDialog(null, "Usuário não logado.");
            return;
        }

        if (nota < 1 || nota > 5) {
            JOptionPane.showMessageDialog(null, "Nota inválida.");
            return;
        }

        Avaliacao avaliacao = new Avaliacao(
                usuarioAtivo,
                album,
                nota,
                comentario
        );

        repository.adicionar(avaliacao);
    }


    public List<Avaliacao> listarPorAlbum(Album album) {
        return repository.listarPorAlbum(album);
    }


    public List<Avaliacao> listarPorUsuario(Usuario usuario) {
        return repository.listarPorUsuario(usuario);
    }


    public double calcularMediaAlbum(Album album) {

        List<Avaliacao> avaliacoes = repository.listarPorAlbum(album);

        int soma = 0;

        for (Avaliacao a : avaliacoes) {
            soma += a.getNota();
        }

        if (avaliacoes.isEmpty()) {
            return 0;
        }

        return (double) soma / avaliacoes.size();
    }


    public void removerAvaliacao(Avaliacao avaliacao) {
        repository.remover(avaliacao);
    }
}