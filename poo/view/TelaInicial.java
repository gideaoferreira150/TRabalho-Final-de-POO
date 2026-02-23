package view;

import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;

public class TelaInicial extends JFrame {

    public TelaInicial(UsuarioService usuarioService, AlbumService albumService, AvaliacaoService avaliacaoService) {
        setTitle("Albumbox 🎵");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(3, 1, 10, 10));

        JLabel titulo = new JLabel("Albumbox 🎵", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        add(titulo);

        JButton btnLogin = new JButton("Entrar");
        JButton btnCadastrar = new JButton("Cadastrar");
        add(btnLogin);
        add(btnCadastrar);

        btnLogin.addActionListener(e -> {
            new LoginTela(usuarioService, albumService, avaliacaoService);
            dispose();
        });

        btnCadastrar.addActionListener(e -> {
            new CadastroTela(usuarioService, albumService, avaliacaoService);
            dispose();
        });

        setVisible(true);
    }
}
