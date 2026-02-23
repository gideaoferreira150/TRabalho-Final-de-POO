package view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import model.Usuario;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.album.AlbumFormTela;
import view.feed.FeedTela;

public class MenuTela extends JFrame {

    private UsuarioService usuarioService;
    private AlbumService albumService;
    private AvaliacaoService avaliacaoService;

    public MenuTela(UsuarioService usuarioService,
                    AlbumService albumService,
                    AvaliacaoService avaliacaoService) {

        this.usuarioService = usuarioService;
        this.albumService = albumService;
        this.avaliacaoService = avaliacaoService;

        Usuario usuarioAtivo = usuarioService.getUsuarioAtivo();

        if (usuarioAtivo == null) {
            JOptionPane.showMessageDialog(this, "Usuário não está logado.");
            dispose();
            return;
        }

        setTitle("Albumbox 🎵");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(TemaUtil.FUNDO);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(TemaUtil.FUNDO);
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel lblUsuario = new JLabel("Olá, " + usuarioAtivo.getNome());
        lblUsuario.setFont(FonteUtil.TEXTO_NORMAL);
        lblUsuario.setForeground(TemaUtil.TEXTO);

        JPanel menuDireita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        menuDireita.setOpaque(false);

        JLabel linkPerfil = criarLink("Meu perfil");
        JLabel linkBuscar = criarLink("Buscar usuários");
        JLabel linkAvaliar = criarLink("Avaliar álbum");
        JLabel linkNovo = criarLink("Novo álbum");
        JLabel linkLogout = criarLink("Sair");

        linkPerfil.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new PerfilUsuarioTela(
                        usuarioAtivo,
                        usuarioService,
                        avaliacaoService,
                        albumService
                );
            }
        });

        linkBuscar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new BuscarUsuariosTela(
                        usuarioService,
                        avaliacaoService,
                        albumService
                );
            }
        });

        linkAvaliar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JOptionPane.showMessageDialog(
                        MenuTela.this,
                        "Selecione um álbum no feed para avaliá-lo."
                );
            }
        });

        linkNovo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new AlbumFormTela(albumService);
            }
        });

        linkLogout.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                usuarioService.logout();
                dispose();
                new LoginTela(usuarioService, albumService, avaliacaoService);
            }
        });

        menuDireita.add(linkPerfil);
        menuDireita.add(linkBuscar); 
        menuDireita.add(linkAvaliar);
        menuDireita.add(linkNovo);
        menuDireita.add(linkLogout);

        topBar.add(lblUsuario, BorderLayout.WEST);
        topBar.add(menuDireita, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        FeedTela feed = new FeedTela(
                albumService,
                avaliacaoService,
                usuarioService
        );

        add(feed, BorderLayout.CENTER);

        setVisible(true);
    }

    private JLabel criarLink(String texto) {

        JLabel lbl = new JLabel(texto);
        lbl.setFont(FonteUtil.TEXTO_NORMAL);
        lbl.setForeground(TemaUtil.TEXTO);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        lbl.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                lbl.setForeground(TemaUtil.DESTAQUE);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                lbl.setForeground(TemaUtil.TEXTO);
            }
        });

        return lbl;
    }
}
