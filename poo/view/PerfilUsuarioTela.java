package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import model.Album;
import model.Avaliacao;
import model.Usuario;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.components.AlbumCard;

public class PerfilUsuarioTela extends JFrame {

    private UsuarioService usuarioService;
    private AvaliacaoService avaliacaoService;
    private AlbumService albumService;
    private Usuario usuarioPerfil;
    private JPanel painelConteudo;

    public PerfilUsuarioTela(Usuario usuarioPerfil,
                             UsuarioService usuarioService,
                             AvaliacaoService avaliacaoService,
                             AlbumService albumService) {

        this.usuarioPerfil = usuarioPerfil;
        this.usuarioService = usuarioService;
        this.avaliacaoService = avaliacaoService;
        this.albumService = albumService;

        if (usuarioPerfil == null) {
            JOptionPane.showMessageDialog(null, "Usuário inválido.");
            dispose();
            return;
        }

        setTitle("Perfil - " + usuarioPerfil.getNome());
        setSize(600, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        getContentPane().setBackground(TemaUtil.FUNDO);
        setLayout(new BorderLayout());

        add(criarCabecalho(), BorderLayout.NORTH);

        painelConteudo = new JPanel();
        painelConteudo.setLayout(new BoxLayout(painelConteudo, BoxLayout.Y_AXIS));
        painelConteudo.setOpaque(false);

        JScrollPane scroll = new JScrollPane(painelConteudo);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(scroll, BorderLayout.CENTER);

        carregarConteudo();
        setVisible(true);
    }

    private JPanel criarCabecalho() {
        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(TemaUtil.FUNDO);
        topo.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        JPanel painelUsuario = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        painelUsuario.setOpaque(false);

        JLabel lblFoto = new JLabel();
        lblFoto.setPreferredSize(new Dimension(80, 80));
        lblFoto.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        
        if (usuarioPerfil.getFotoPerfil() != null && !usuarioPerfil.getFotoPerfil().isEmpty()) {
            ImageIcon icon = new ImageIcon(usuarioPerfil.getFotoPerfil());
            Image img = icon.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            lblFoto.setIcon(new ImageIcon(img));
        } else {
            lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
            lblFoto.setText("S/ Foto");
            lblFoto.setForeground(Color.GRAY);
        }

        JPanel painelTexto = new JPanel(new GridLayout(2, 1));
        painelTexto.setOpaque(false);
        
        JLabel nome = new JLabel(usuarioPerfil.getNome());
        nome.setFont(FonteUtil.TITULO_SECAO);
        nome.setForeground(TemaUtil.TEXTO);

        int seguidores = usuarioService.listarSeguidores(usuarioPerfil).size();
        int seguindo = usuarioService.listarSeguindo(usuarioPerfil).size();
        JLabel info = new JLabel(seguidores + " seguidores  •  " + seguindo + " seguindo");
        info.setForeground(TemaUtil.TEXTO);

        painelTexto.add(nome);
        painelTexto.add(info);

        painelUsuario.add(lblFoto);
        painelUsuario.add(painelTexto);
        
        topo.add(painelUsuario, BorderLayout.WEST);

        JPanel painelAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelAcoes.setOpaque(false);

        Usuario ativo = usuarioService.getUsuarioAtivo();

        if (ativo != null) {
            if (ativo.getId() == usuarioPerfil.getId()) {
                JButton btnMudarFoto = new JButton("Alterar Foto");
                btnMudarFoto.addActionListener(e -> {
                    JFileChooser chooser = new JFileChooser();
                    chooser.setDialogTitle("Selecione sua foto de perfil");
                    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                        String caminho = chooser.getSelectedFile().getAbsolutePath();
                        usuarioService.atualizarFotoPerfil(caminho);
                        JOptionPane.showMessageDialog(this, "Foto atualizada!");
                        
                        dispose();
                        new PerfilUsuarioTela(usuarioPerfil, usuarioService, avaliacaoService, albumService);
                    }
                });
                painelAcoes.add(btnMudarFoto);
            } else {
                boolean jaSegue = usuarioService.listarSeguindo(ativo).stream()
                        .anyMatch(u -> u.getId() == usuarioPerfil.getId());

                JButton btnSeguir = new JButton(jaSegue ? "Deixar de seguir" : "Seguir");
                btnSeguir.addActionListener(e -> {
                    if (jaSegue) usuarioService.deixarDeSeguirUsuario(usuarioPerfil);
                    else usuarioService.seguirUsuario(usuarioPerfil);
                    dispose();
                    new PerfilUsuarioTela(usuarioPerfil, usuarioService, avaliacaoService, albumService);
                });
                painelAcoes.add(btnSeguir);
            }
        }

        topo.add(painelAcoes, BorderLayout.EAST);
        return topo;
    }

    private void carregarConteudo() {
        painelConteudo.removeAll();
        JPanel secaoFavoritos = criarSecaoFavoritos();
        if (secaoFavoritos != null) {
            painelConteudo.add(secaoFavoritos);
            painelConteudo.add(Box.createVerticalStrut(25));
        }
        criarSecaoAvaliacoes();
        painelConteudo.revalidate();
        painelConteudo.repaint();
    }

    private JPanel criarSecaoFavoritos() {
        List<Album> favoritos = usuarioPerfil.getAlbunsFavoritos();
        if (favoritos == null || favoritos.isEmpty()) return null;

        JPanel secao = new JPanel();
        secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
        secao.setOpaque(false);
        secao.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JLabel titulo = new JLabel("ÁLBUNS FAVORITOS");
        titulo.setFont(FonteUtil.TITULO_SECAO);
        titulo.setForeground(TemaUtil.TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        secao.add(titulo);
        secao.add(Box.createVerticalStrut(15)); 

        JPanel grade = new JPanel(new GridLayout(0, 5, 10, 10)); 
        grade.setOpaque(false);
        for (Album a : favoritos) {
            grade.add(new AlbumCard(a, avaliacaoService, usuarioService, albumService));
        }

        JPanel centralizador = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centralizador.setOpaque(false);
        centralizador.add(grade);
        secao.add(centralizador);
        return secao;
    }

    private void criarSecaoAvaliacoes() {
        List<Avaliacao> avaliacoes = avaliacaoService.listarPorUsuario(usuarioPerfil);
        JLabel titulo = new JLabel("Avaliações", SwingConstants.CENTER);
        titulo.setFont(FonteUtil.TITULO_SECAO);
        titulo.setForeground(TemaUtil.TEXTO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelConteudo.add(titulo);
        painelConteudo.add(Box.createVerticalStrut(10));

        if (avaliacoes.isEmpty()) {
            JLabel vazio = new JLabel("Nenhuma avaliação ainda.");
            vazio.setFont(FonteUtil.TEXTO_NORMAL);
            vazio.setForeground(TemaUtil.TEXTO);
            vazio.setAlignmentX(Component.CENTER_ALIGNMENT);
            painelConteudo.add(vazio);
            return;
        }

        JPanel lista = new JPanel();
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));
        lista.setOpaque(false);
        lista.setBorder(BorderFactory.createEmptyBorder(0, 60, 20, 60));

        Usuario ativo = usuarioService.getUsuarioAtivo();
        boolean ehPerfilProprio = ativo != null && ativo.getId() == usuarioPerfil.getId();

        for (Avaliacao a : avaliacoes) {
            lista.add(criarCardAvaliacao(a, ehPerfilProprio));
            lista.add(Box.createVerticalStrut(10));
        }
        painelConteudo.add(lista);
    }

    private JPanel criarCardAvaliacao(Avaliacao avaliacao, boolean podeEditar) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(TemaUtil.BLOCO);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        String tituloAlbum = avaliacao.getAlbum().getTitulo() + " – " + avaliacao.getAlbum().getArtista();
        JLabel lblTopo = new JLabel(tituloAlbum);
        lblTopo.setFont(FonteUtil.TEXTO_NORMAL);
        lblTopo.setForeground(TemaUtil.TEXTO);

        JLabel lblNota = new JLabel("Nota: " + avaliacao.getNota() + " ⭐");
        lblNota.setFont(FonteUtil.TEXTO_PEQUENO);
        lblNota.setForeground(TemaUtil.TEXTO);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(lblTopo, BorderLayout.CENTER);
        topo.add(lblNota, BorderLayout.EAST);

        JTextArea txt = new JTextArea(avaliacao.getComentario());
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setEditable(false);
        txt.setOpaque(false);
        txt.setFont(FonteUtil.TEXTO_PEQUENO);
        txt.setForeground(TemaUtil.TEXTO);

        card.add(topo, BorderLayout.NORTH);
        card.add(txt, BorderLayout.CENTER);

        if (podeEditar) {
            JButton remover = new JButton("Remover");
            remover.addActionListener(e -> {
                avaliacaoService.removerAvaliacao(avaliacao);
                carregarConteudo();
            });
            JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            painelBotoes.setOpaque(false);
            painelBotoes.add(remover);
            card.add(painelBotoes, BorderLayout.SOUTH);
        }
        return card;
    }
}