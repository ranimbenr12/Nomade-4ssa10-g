package esprit.user.dto;

import esprit.user.entity.Adresse;

public record AdresseDto(String rue, String ville, String gouvernorat, String codePostal, String pays) {

    public static AdresseDto from(Adresse a) {
        if (a == null) return null;
        return new AdresseDto(a.getRue(), a.getVille(), a.getGouvernorat(), a.getCodePostal(), a.getPays());
    }

    public Adresse toEntity() {
        Adresse a = new Adresse();
        a.setRue(rue);
        a.setVille(ville);
        a.setGouvernorat(gouvernorat);
        a.setCodePostal(codePostal);
        a.setPays(pays);
        return a;
    }
}
