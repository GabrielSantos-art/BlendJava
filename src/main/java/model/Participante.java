package model;

//CREATE TABLE participantes(
//id INT PRIMARY KEY AUTO_INCREMENT,
//nome VARCHAR(150) NOT NULL,
//email VARCHAR(150) NOT NULL,
//telefone VARCHAR(150) NOT NULL
//);

public class Participante {
    public enum status{
        PENDENTE,
        EM_ANDAMENTO,
        CONCLUIDO,
        CANCELADO
    }

    private int id;
    private String nome;
    private  String email;
    private String telefone;
    private status status_pag;

    public Participante(){
    }

    public Participante(int id, String nome, String email, String telefone, status status_pag){
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.status_pag = status_pag;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public Enum getStatus() { return status_pag; }
    public void setStatus(status status_pag) { this.status_pag = status_pag; }
}
