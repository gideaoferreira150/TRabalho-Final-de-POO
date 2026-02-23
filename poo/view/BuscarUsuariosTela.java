package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import model.Usuario;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;

public class BuscarUsuariosTela extends JFrame {

    private UsuarioService usuarioService;
    private AvaliacaoService avaliacaoService;
    private AlbumService albumService;

    private JPanel painelResultados;

    public BuscarUsuariosTela(UsuarioService usuarioService,
                               AvaliacaoService avaliacaoService,
                               AlbumService albumService) {

        this.usuarioService = usuarioService;
        this.avaliacaoService = avaliacaoService;
        this.albumService = albumService;

        setTitle("Buscar Usuários");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(TemaUtil.FUNDO);

        JPanel topo = new JPanel(new BorderLayout(10, 0));
        topo.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        topo.setOpaque(false);

        JTextField campoBusca = new JTextField();
        campoBusca.setFont(FonteUtil.TEXTO_NORMAL);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setFocusPainted(false);
        btnBuscar.setPreferredSize(new Dimension(90, 32)); 

        topo.add(campoBusca, BorderLayout.CENTER);
        topo.add(btnBuscar, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);

        painelResultados = new JPanel();
        painelResultados.setLayout(new BoxLayout(painelResultados, BoxLayout.Y_AXIS));
        painelResultados.setOpaque(false);
        painelResultados.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JScrollPane scroll = new JScrollPane(painelResultados);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.setOpaque(false);

        add(scroll, BorderLayout.CENTER);

        btnBuscar.addActionListener(e -> buscar(campoBusca.getText()));

        setVisible(true);
    }

    private void buscar(String nome) {

        painelResultados.removeAll();

        List<Usuario> usuarios = usuarioService.buscarPorNome(nome);
        Usuario ativo = usuarioService.getUsuarioAtivo();

        if (usuarios.isEmpty()) {

            JLabel vazio = new JLabel("Nenhum usuário encontrado.");
            vazio.setForeground(TemaUtil.TEXTO);
            vazio.setAlignmentX(Component.CENTER_ALIGNMENT);

            painelResultados.add(vazio);
        }

        for (Usuario u : usuarios) {

            if (u.getId() == ativo.getId())
                continue;

            JPanel linha = new JPanel(new BorderLayout());
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50)); 
            linha.setBackground(TemaUtil.BLOCO);
            linha.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            JLabel nomeLbl = new JLabel(u.getNome());
            nomeLbl.setFont(FonteUtil.TEXTO_NORMAL);
            nomeLbl.setForeground(TemaUtil.TEXTO);

            JButton btnPerfil = new JButton("Ver perfil");
            btnPerfil.setFocusPainted(false);
            btnPerfil.setPreferredSize(new Dimension(100, 28)); 

            btnPerfil.addActionListener(e -> {
                new PerfilUsuarioTela(
                        u,
                        usuarioService,
                        avaliacaoService,
                        albumService
                );
            });

            linha.add(nomeLbl, BorderLayout.WEST);

            JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            direita.setOpaque(false);
            direita.add(btnPerfil);

            linha.add(direita, BorderLayout.EAST);

            painelResultados.add(linha);
            painelResultados.add(Box.createVerticalStrut(8));
        }

        painelResultados.revalidate();
        painelResultados.repaint();
    }
}
