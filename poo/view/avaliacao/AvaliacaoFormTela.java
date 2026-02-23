package view.avaliacao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import model.Album;
import model.Usuario;
import service.AvaliacaoService;
import service.UsuarioService;
import view.FonteUtil;
import view.TemaUtil;
import view.components.StarRatingComponent;

public class AvaliacaoFormTela extends JFrame {

    private final UsuarioService usuarioService;
    private final AvaliacaoService avaliacaoService;
    private final Album album;

    private StarRatingComponent estrelas;
    private JTextArea txtComentario;

    public AvaliacaoFormTela(UsuarioService usuarioService,
                             AvaliacaoService avaliacaoService,
                             Album album) {

        this.usuarioService = usuarioService;
        this.avaliacaoService = avaliacaoService;
        this.album = album;

        Usuario usuarioAtivo = usuarioService.getUsuarioAtivo();
        if (usuarioAtivo == null) {
            JOptionPane.showMessageDialog(this, "Você precisa estar logado para avaliar.");
            dispose();
            return;
        }

        setTitle("Avaliar álbum");
        setSize(420, 460);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        montarTela();

        setVisible(true);
    }

    private void montarTela() {

        JPanel principal = new JPanel();
        principal.setLayout(new BoxLayout(principal, BoxLayout.Y_AXIS));
        principal.setBackground(TemaUtil.FUNDO);
        principal.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));

        principal.add(criarResumoAlbum());
        principal.add(Box.createVerticalStrut(16));
        principal.add(criarBlocoAvaliacao());

        setContentPane(principal);
    }

    private JPanel criarResumoAlbum() {

        JPanel bloco = new JPanel(new BorderLayout(12, 0));
        bloco.setBackground(TemaUtil.BLOCO);
        bloco.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JLabel capa = criarLabelCapa(70, 70);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel lblTitulo = new JLabel(album.getTitulo());
        lblTitulo.setFont(FonteUtil.TEXTO_NORMAL);
        lblTitulo.setForeground(TemaUtil.TEXTO);

        JLabel lblArtista = new JLabel(album.getArtista());
        lblArtista.setFont(FonteUtil.TEXTO_PEQUENO);
        lblArtista.setForeground(TemaUtil.TEXTO);

        info.add(lblTitulo);
        info.add(Box.createVerticalStrut(4));
        info.add(lblArtista);

        bloco.add(capa, BorderLayout.WEST);
        bloco.add(info, BorderLayout.CENTER);

        return bloco;
    }

    private JPanel criarBlocoAvaliacao() {

        JPanel bloco = new JPanel();
        bloco.setLayout(new BoxLayout(bloco, BoxLayout.Y_AXIS));
        bloco.setBackground(TemaUtil.BLOCO);
        bloco.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));

        JLabel lblNota = new JLabel("Sua nota");
        lblNota.setFont(FonteUtil.TEXTO_NORMAL);
        lblNota.setForeground(TemaUtil.TEXTO);

        estrelas = new StarRatingComponent();

        JLabel lblComentario = new JLabel("Comentário");
        lblComentario.setFont(FonteUtil.TEXTO_NORMAL);
        lblComentario.setForeground(TemaUtil.TEXTO);

        txtComentario = new JTextArea(5, 20);
        txtComentario.setLineWrap(true);
        txtComentario.setWrapStyleWord(true);
        txtComentario.setFont(FonteUtil.TEXTO_NORMAL);

        JScrollPane scroll = new JScrollPane(txtComentario);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JButton btnSalvar = new JButton("Salvar avaliação");

        btnSalvar.addActionListener(e -> salvar());

        bloco.add(lblNota);
        bloco.add(Box.createVerticalStrut(6));
        bloco.add(estrelas);
        bloco.add(Box.createVerticalStrut(12));
        bloco.add(lblComentario);
        bloco.add(Box.createVerticalStrut(6));
        bloco.add(scroll);
        bloco.add(Box.createVerticalStrut(12));
        bloco.add(btnSalvar);

        return bloco;
    }

    private void salvar() {

        int nota = estrelas.getNota();
        String comentario = txtComentario.getText().trim();

        if (nota == 0) {
            JOptionPane.showMessageDialog(this, "Informe a nota.");
            return;
        }

        avaliacaoService.criarAvaliacao(album, nota, comentario);

        JOptionPane.showMessageDialog(this, "Avaliação registrada!");
        dispose();
    }

    private JLabel criarLabelCapa(int largura, int altura) {

        try {

            File f = new File(album.getCaminhoCapa());

            if (f.exists()) {

                Image img = ImageIO.read(f);

                if (img != null) {

                    Image scaled =
                            img.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);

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