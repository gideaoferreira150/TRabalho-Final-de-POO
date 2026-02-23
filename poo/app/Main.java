package app;


import repository.AlbumRepository;
import repository.AvaliacaoRepository;
import repository.UsuarioRepository;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.TelaInicial;

public class Main {
    public static void main(String[] args) {
        UsuarioRepository usuarioRepo = new UsuarioRepository();
        AlbumRepository albumRepo = new AlbumRepository();
        AvaliacaoRepository avaliacaoRepo = new AvaliacaoRepository();

        UsuarioService usuarioService = new UsuarioService(usuarioRepo);
        AlbumService albumService = new AlbumService(albumRepo);
        AvaliacaoService avaliacaoService = new AvaliacaoService(avaliacaoRepo, usuarioService);

        new TelaInicial(usuarioService, albumService, avaliacaoService);
    }
}
