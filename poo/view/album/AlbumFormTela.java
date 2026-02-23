package view.album;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import service.AlbumService;

public class AlbumFormTela extends JFrame {

    private AlbumService albumService;

    private JTextField txtTitulo;
    private JTextField txtArtista;
    private JTextField txtAno;

    private JLabel lblPreview;
    private JLabel lblNomeArquivo;

    private String nomeArquivoCapa = null;

    public AlbumFormTela(AlbumService albumService) {

        this.albumService = albumService;

        setTitle("Novo Álbum");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(painelPrincipal);

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        txtTitulo = new JTextField();
        txtArtista = new JTextField();
        txtAno = new JTextField();

        form.add(new JLabel("Título:"));
        form.add(txtTitulo);

        form.add(new JLabel("Artista:"));
        form.add(txtArtista);

        form.add(new JLabel("Ano:"));
        form.add(txtAno);

        JButton btnEscolherCapa = new JButton("Escolher capa");
        lblNomeArquivo = new JLabel("Nenhuma imagem selecionada");

        form.add(btnEscolherCapa);
        form.add(lblNomeArquivo);

        painelPrincipal.add(form, BorderLayout.CENTER);

        lblPreview = new JLabel();
        lblPreview.setPreferredSize(new Dimension(100, 100));
        lblPreview.setHorizontalAlignment(SwingConstants.CENTER);
        painelPrincipal.add(lblPreview, BorderLayout.EAST);

        JButton btnSalvar = new JButton("Salvar álbum");
        painelPrincipal.add(btnSalvar, BorderLayout.SOUTH);

        btnEscolherCapa.addActionListener(e -> escolherCapa());
        btnSalvar.addActionListener(e -> salvarAlbum());

        setVisible(true);
    }

    private void escolherCapa() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Escolher imagem da capa");

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION)
            return;

        File arquivoOrigem = chooser.getSelectedFile();
        String nome = arquivoOrigem.getName().toLowerCase();

        if (!nome.endsWith(".jpg") && !nome.endsWith(".jpeg") && !nome.endsWith(".png")) {
            JOptionPane.showMessageDialog(this, "Selecione uma imagem JPG ou PNG.");
            return;
        }

        try {
            File pastaDestino = new File("imagens");
            if (!pastaDestino.exists()) pastaDestino.mkdirs();

            File arquivoDestino = new File(pastaDestino, arquivoOrigem.getName());

            if (arquivoDestino.exists()) {
                int op = JOptionPane.showConfirmDialog(
                        this,
                        "Já existe uma imagem com esse nome.\nDeseja substituir?",
                        "Atenção",
                        JOptionPane.YES_NO_OPTION
                );
                if (op != JOptionPane.YES_OPTION) return;
            }

            Files.copy(
                    arquivoOrigem.toPath(),
                    arquivoDestino.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );

            nomeArquivoCapa = arquivoOrigem.getName(); 
            lblNomeArquivo.setText(nomeArquivoCapa);

            ImageIcon icon = new ImageIcon(arquivoDestino.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            lblPreview.setIcon(new ImageIcon(img));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao copiar imagem:\n" + ex.getMessage());
        }
    }

    private void salvarAlbum() {

        String titulo = txtTitulo.getText().trim();
        String artista = txtArtista.getText().trim();
        String anoStr = txtAno.getText().trim();

        if (titulo.isEmpty() || artista.isEmpty() || anoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos.");
            return;
        }

        if (nomeArquivoCapa == null) {
            JOptionPane.showMessageDialog(this, "Selecione uma capa para o álbum.");
            return;
        }

        int ano;
        try {
            ano = Integer.parseInt(anoStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ano inválido.");
            return;
        }

        albumService.criarAlbum(
                titulo,
                artista,
                nomeArquivoCapa,
                ano
        );

        JOptionPane.showMessageDialog(this, "Álbum cadastrado com sucesso!");
        dispose();
    }
}