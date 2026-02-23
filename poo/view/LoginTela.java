package view;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;

public class LoginTela extends JFrame {

    public LoginTela(UsuarioService usuarioService, AlbumService albumService, AvaliacaoService avaliacaoService) {
        setTitle("Login");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 5, 5));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTextField txtEmail = new JTextField();
        JPasswordField txtSenha = new JPasswordField();

        add(new JLabel("Email:"));
        add(txtEmail);
        add(new JLabel("Senha:"));
        add(txtSenha);

        JButton btnEntrar = new JButton("Entrar");
        JButton btnVoltar = new JButton("Voltar");
        add(btnEntrar);
        add(btnVoltar);

        btnEntrar.addActionListener(e -> {
            String email = txtEmail.getText();
            String senha = new String(txtSenha.getPassword());

            if (email.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha email e senha!");
                return;
            }

            boolean sucesso = usuarioService.login(email, senha);
            if (sucesso) {
                JOptionPane.showMessageDialog(this, "Login realizado com sucesso!");
                new MenuTela(usuarioService, albumService, avaliacaoService);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Email ou senha incorretos!");
            }
        });

        btnVoltar.addActionListener(e -> {
            new TelaInicial(usuarioService, albumService, avaliacaoService);
            dispose();
        });

        setVisible(true);
    }
}

