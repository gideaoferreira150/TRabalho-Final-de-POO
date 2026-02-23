package view.components;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import model.Album;
import service.AlbumService;
import service.AvaliacaoService;
import service.UsuarioService;
import view.AlbumDetalheTela;

public class AlbumCard extends JPanel {

    private static final int WIDTH = 140;
    private static final int HEIGHT = 200;
    private static final int RADIUS = 14;

    private BufferedImage original;
    private BufferedImage scaledNormal;
    private BufferedImage scaledHover;

    private boolean hover = false;

    private Album album;
    private AvaliacaoService avaliacaoService;
    private UsuarioService usuarioService;
    private AlbumService albumService;

    public AlbumCard(Album album,
                     AvaliacaoService avaliacaoService,
                     UsuarioService usuarioService,
                     AlbumService albumService) {

        this.album = album;
        this.avaliacaoService = avaliacaoService;
        this.usuarioService = usuarioService;
        this.albumService = albumService;

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        carregarImagem();

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    usuarioService.alternarFavorito(album);
                    repaint();
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    new AlbumDetalheTela(album, avaliacaoService, usuarioService, albumService);
                }
            }
        });
    }

    private void carregarImagem() {
        try {
            File arquivoCapa = new File("imagens/" + album.getCaminhoCapa());
            if (arquivoCapa.exists()) {
                original = ImageIO.read(arquivoCapa);
                scaledNormal = resize(original, WIDTH, HEIGHT);
                scaledHover = resize(original, (int)(WIDTH*1.05), (int)(HEIGHT*1.05));
            }
        } catch (Exception e) {
            original = null;
        }
    }

    private BufferedImage resize(BufferedImage img, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return out;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        Shape clip = new RoundRectangle2D.Double(0, 0, WIDTH, HEIGHT, RADIUS, RADIUS);
        g2.setClip(clip);

        if (original != null) {
            if (hover && scaledHover != null) {
                int dx = (scaledHover.getWidth() - WIDTH) / 2;
                int dy = (scaledHover.getHeight() - HEIGHT) / 2;
                g2.drawImage(scaledHover, -dx, -dy, null);
                g2.setColor(new Color(0,0,0,80));
                g2.fillRect(0,0,WIDTH,HEIGHT);
            } else {
                g2.drawImage(scaledNormal, 0,0,null);
            }
        } else {
            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(0,0,WIDTH,HEIGHT);
        }

        if (usuarioService.getUsuarioAtivo() != null &&
            usuarioService.getUsuarioAtivo().getAlbunsFavoritos().contains(album)) {

            g2.setColor(new Color(0,0,0,150));
            g2.fillOval(WIDTH-30,5,25,25);
            g2.setColor(Color.RED);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("❤", WIDTH-25, 23);
        }

        g2.setClip(null);
        g2.dispose();
    }
}