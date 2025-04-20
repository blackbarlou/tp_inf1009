package model;

public class Connexion {
    public int identifiantConnexion;     // ID attribué par ET (côté transport)
    public int numeroConnexion;          // Numéro logique attribué par ER (côté réseau)
    public int adresseSource;
    public int adresseDestination;
    public Etat etat;

    public Connexion( int identifiantConnexion, int adresseSource, int adresseDestination, Etat etat ) {
        this.identifiantConnexion = identifiantConnexion;
        this.adresseSource = adresseSource;
        this.adresseDestination = adresseDestination;
        this.etat = etat;
    }

    public void setNumeroConnexion ( int numeroConnexion ) {
        this.numeroConnexion = numeroConnexion;
    }
    @Override
    public String toString (){
        return "Connexion {" +
                "id = " + identifiantConnexion +
                "numero de connexion = " + numeroConnexion +
                "src = " + adresseSource +
                "dest = " + adresseDestination +
                "etat de la connexion : " + etat +
                "}";
    }
}
