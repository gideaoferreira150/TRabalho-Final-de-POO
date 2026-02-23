package view.feed;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import model.Album;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.FonteUtil;
import view.TemaUtil;
import view.components.AlbumCard;

public class FeedTela extends JPanel {

    private AlbumService albumService;
    private AvaliacaoService avaliacaoService;
    private UsuarioService usuarioService;

    private JPanel container;
    private JTextField campoBusca;
    private JButton botaoVoltar;

    public FeedTela(AlbumService albumService,
                    AvaliacaoService avaliacaoService,
                    UsuarioService usuarioService) {

        this.albumService = albumService;
        this.avaliacaoService = avaliacaoService;
        this.usuarioService = usuarioService;

        setLayout(new BorderLayout());
        setBackground(TemaUtil.FUNDO);

        add(criarBarraBusca(), BorderLayout.NORTH);

        container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(TemaUtil.FUNDO);

        JScrollPane scroll = new JScrollPane(container);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);

        add(scroll, BorderLayout.CENTER);

        carregarFeed();
    }

    private JPanel criarBarraBusca() {

        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));
        painel.setBackground(TemaUtil.FUNDO);

        campoBusca = new JTextField();
        campoBusca.setFont(FonteUtil.TEXTO_NORMAL);

        JButton botaoBuscar = new JButton("Buscar");
        botaoVoltar = new JButton("Voltar ao feed");
        botaoVoltar.setVisible(false);

        botaoBuscar.addActionListener(e -> executarBusca());
        botaoVoltar.addActionListener(e -> {
            campoBusca.setText("");
            botaoVoltar.setVisible(false);
            carregarFeed();
        });

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botoes.setOpaque(false);
        botoes.add(botaoBuscar);
        botoes.add(botaoVoltar);

        painel.add(campoBusca, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.EAST);

        return painel;
    }

    private void executarBusca() {

        String texto = campoBusca.getText().trim();

        if (texto.isEmpty()) {
            carregarFeed();
            return;
        }

        List<Album> resultado =
                albumService.buscarTituloOuArtista(texto);

        container.removeAll();
        adicionarSecaoAlbuns("Resultado da busca", resultado, 20);

        botaoVoltar.setVisible(true);

        container.revalidate();
        container.repaint();
    }

    private void carregarFeed() {

        container.removeAll();
        botaoVoltar.setVisible(false);

        List<Album> ultimos =
                albumService.lerUltimos(10);

        adicionarSecaoAlbuns("Últimos cadastrados", ultimos, 10);

        List<Album> melhores =
                albumService.listarMaisBemAvaliados(10);

        adicionarSecaoAlbuns("Mais bem avaliados", melhores, 10);

        adicionarSecaoArtigos();

        container.revalidate();
        container.repaint();
    }

    private void adicionarSecaoAlbuns(String titulo,
                                      List<Album> albuns,
                                      int limite) {

        if (albuns == null || albuns.isEmpty()) return;

        JPanel secao = new JPanel();
        secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
        secao.setOpaque(false);
        secao.setBorder(BorderFactory.createEmptyBorder(18, 60, 12, 60));

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(FonteUtil.TITULO_SECAO);
        lbl.setForeground(TemaUtil.TEXTO);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        secao.add(lbl);
        secao.add(Box.createVerticalStrut(8));

        JPanel grade = new JPanel(new GridLayout(0, 5, 6, 6));
        grade.setBackground(TemaUtil.FUNDO);

        int count = 0;

        for (Album album : albuns) {

            if (count >= limite)
                break;

            grade.add(
                    new AlbumCard(
                            album,
                            avaliacaoService,
                            usuarioService,
                            albumService
                    )
            );

            count++;
        }

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(grade);

        secao.add(wrapper);

        container.add(secao);
    }

    private void adicionarSecaoArtigos() {

        JPanel secao = new JPanel();
        secao.setLayout(new BoxLayout(secao, BoxLayout.Y_AXIS));
        secao.setOpaque(false);
        secao.setBorder(BorderFactory.createEmptyBorder(24, 60, 30, 60));

        JLabel lbl = new JLabel("Artigos e opiniões");
        lbl.setFont(FonteUtil.TITULO_SECAO);
        lbl.setForeground(TemaUtil.TEXTO);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        secao.add(lbl);
        secao.add(Box.createVerticalStrut(12));

        secao.add(criarArtigoFake(
                "Por que OK Computer ainda é um dos álbuns mais influentes dos anos 90",
                "Crítica • 6 min de leitura"
        ));

        secao.add(Box.createVerticalStrut(10));

        secao.add(criarArtigoFake(
                "A reinvenção do pop eletrônico em Random Access Memories",
                "Análise • 4 min de leitura"
        ));

        secao.add(Box.createVerticalStrut(10));

        secao.add(criarArtigoFake(
                "Abbey Road: o adeus perfeito dos Beatles",
                "Especial • 5 min de leitura"
        ));

        container.add(secao);
    }

    private JPanel criarArtigoFake(String titulo, String meta) {

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(TemaUtil.BLOCO);
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(900, 70));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FonteUtil.TEXTO_NORMAL);
        lblTitulo.setForeground(TemaUtil.TEXTO);

        JLabel lblMeta = new JLabel(meta);
        lblMeta.setFont(FonteUtil.TEXTO_PEQUENO);
        lblMeta.setForeground(TemaUtil.TEXTO);

        card.add(lblTitulo, BorderLayout.CENTER);
        card.add(lblMeta, BorderLayout.SOUTH);

        return card;
    }
}