package view;

import java.awt.GridLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import model.Usuario;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;

public class CadastroTela extends JFrame {

    public CadastroTela(UsuarioService usuarioService, AlbumService albumService, AvaliacaoService avaliacaoService) {
        setTitle("Cadastro");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(4, 2, 5, 5));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTextField txtNome = new JTextField();
        JTextField txtEmail = new JTextField();
        JPasswordField txtSenha = new JPasswordField();

        add(new JLabel("Nome:"));
        add(txtNome);
        add(new JLabel("Email:"));
        add(txtEmail);
        add(new JLabel("Senha:"));
        add(txtSenha);

        JButton btnCadastrar = new JButton("Cadastrar");
        JButton btnVoltar = new JButton("Voltar");
        add(btnCadastrar);
        add(btnVoltar);

        btnCadastrar.addActionListener(e -> {
            String nome = txtNome.getText();
            String email = txtEmail.getText();
            String senha = new String(txtSenha.getPassword());

            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
                return;
            }

            Usuario usuario = usuarioService.criarUsuario(nome, email, senha);
            JOptionPane.showMessageDialog(this, "Cadastro realizado! Você já está logado.");
            new MenuTela(usuarioService, albumService, avaliacaoService);
            dispose();
        });

        btnVoltar.addActionListener(e -> {
            new TelaInicial(usuarioService, albumService, avaliacaoService);
            dispose();
        });

        setVisible(true);
    }
}
