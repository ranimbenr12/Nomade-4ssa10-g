package esprit.user.entity;

import jakarta.persistence.Embeddable;

@Embeddable
public class Adresse {

    private String rue;
    private String ville;
    private String gouvernorat;
    private String codePostal;
    private String pays;

    public Adresse() {
    }

    public String getRue() { return rue; }
    public void setRue(String rue) { this.rue = rue; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getGouvernorat() { return gouvernorat; }
    public void setGouvernorat(String gouvernorat) { this.gouvernorat = gouvernorat; }

    public String getCodePostal() { return codePostal; }
    public void setCodePostal(String codePostal) { this.codePostal = codePostal; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }
}
