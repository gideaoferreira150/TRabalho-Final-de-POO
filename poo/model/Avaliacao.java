package model;

public class Avaliacao {
    private int id;
    private Usuario usuario;
    private Album album;
    private int nota; 
    private String comentario;

    public Avaliacao(int id, Usuario usuario, Album album, int nota, String comentario) {
        this.id = id;
        this.usuario = usuario;
        this.album = album;
        this.nota = nota;
        this.comentario = comentario;
    }

    public Avaliacao(Usuario usuario, Album album, int nota, String comentario) {
        this(0, usuario, album, nota, comentario);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {  
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Album getAlbum() {
        return album;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }
}
