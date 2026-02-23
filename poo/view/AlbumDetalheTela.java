package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import model.Album;
import model.Avaliacao;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.avaliacao.AvaliacaoFormTela;

public class AlbumDetalheTela extends JFrame {

    private final Album album;
    private final AvaliacaoService avaliacaoService;
    private final UsuarioService usuarioService;
    private final AlbumService albumService;

    private JLabel lblMedia;
    private JPanel painelLista;

    public AlbumDetalheTela(Album album,
                            AvaliacaoService avaliacaoService,
                            UsuarioService usuarioService,
                            AlbumService albumService) {

        this.album = album;
        this.avaliacaoService = avaliacaoService;
        this.usuarioService = usuarioService;
        this.albumService = albumService;

        setTitle(album.getTitulo());
        setSize(700, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        montarTela();

        setVisible(true);
    }

    private void montarTela() {

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(TemaUtil.FUNDO);
        principal.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        principal.add(criarTopo(), BorderLayout.NORTH);
        principal.add(criarCentro(), BorderLayout.CENTER);

        setContentPane(principal);
    }

    private JPanel criarTopo() {

        JPanel topo = new JPanel(new BorderLayout(15, 0));
        topo.setBackground(TemaUtil.FUNDO);

        JLabel capa = criarLabelCapa(160, 160);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(TemaUtil.FUNDO);

        JLabel titulo = new JLabel(album.getTitulo());
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));

        lblMedia = new JLabel();
        atualizarMedia();

        JButton btnAvaliar = new JButton("Avaliar este álbum");

        btnAvaliar.addActionListener(e -> {

            new AvaliacaoFormTela(
                    usuarioService,
                    avaliacaoService,
                    album
            );

            SwingUtilities.invokeLater(this::recarregarAvaliacoes);
        });

        info.add(titulo);
        info.add(Box.createVerticalStrut(8));
        info.add(lblMedia);
        info.add(Box.createVerticalStrut(10));
        info.add(btnAvaliar);

        topo.add(capa, BorderLayout.WEST);
        topo.add(info, BorderLayout.CENTER);

        return topo;
    }

    private JScrollPane criarCentro() {

        painelLista = new JPanel();
        painelLista.setLayout(new BoxLayout(painelLista, BoxLayout.Y_AXIS));
        painelLista.setBackground(TemaUtil.FUNDO);

        preencherLista();

        JScrollPane scroll = new JScrollPane(painelLista);
        scroll.setBorder(null);

        return scroll;
    }

    private void preencherLista() {

        painelLista.removeAll();

        List<Avaliacao> avaliacoes =
                avaliacaoService.listarPorAlbum(album);

        if (avaliacoes.isEmpty()) {

            JLabel vazio = new JLabel("Este álbum ainda não possui avaliações.");
            vazio.setBorder(BorderFactory.createEmptyBorder(10,0,0,0));
            painelLista.add(vazio);

        } else {

            for (Avaliacao a : avaliacoes) {
                painelLista.add(criarCardAvaliacao(a));
                painelLista.add(Box.createVerticalStrut(8));
            }
        }

        painelLista.revalidate();
        painelLista.repaint();
    }

    private void recarregarAvaliacoes() {

        atualizarMedia();
        preencherLista();
    }

    private void atualizarMedia() {

        double media = avaliacaoService.calcularMediaAlbum(album);
        lblMedia.setText("Média: " + String.format("%.1f", media));
    }

    private JPanel criarCardAvaliacao(Avaliacao avaliacao) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(TemaUtil.BLOCO);
        card.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        String nomeUsuario = avaliacao.getUsuario().getNome();
        int nota = avaliacao.getNota();
        String comentario = avaliacao.getComentario();

        JLabel topo = new JLabel(nomeUsuario + " – Nota: " + nota);

        JTextArea txt = new JTextArea(comentario);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setEditable(false);
        txt.setOpaque(false);

        card.add(topo, BorderLayout.NORTH);
        card.add(txt, BorderLayout.CENTER);

        return card;
    }

    private JLabel criarLabelCapa(int largura, int altura) {

        try {
            File f = new File("imagens/" + album.getCaminhoCapa());

            if (f.exists()) {
                Image img = ImageIO.read(f);
                if (img != null) {
                    Image scaled = img.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
                    return new JLabel(new ImageIcon(scaled));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        JLabel fallback = new JLabel("Sem capa");
        fallback.setPreferredSize(new Dimension(largura, altura));
        fallback.setHorizontalAlignment(SwingConstants.CENTER);
        fallback.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        return fallback;
    }
}