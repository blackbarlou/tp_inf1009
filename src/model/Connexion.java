package model;

import java.util.Random;


public class Connexion {

    public static final int MAX_ADRESSE = 255;
    private static final Random RANDOM = new Random();


    public int identifiantConnexion;     // ID attribué par ET (côté transport)
    public int numeroConnexion;          // Numéro logique attribué par ER (côté réseau)
    public int adresseSource;
    public int adresseDestination;
    public Etat etat;

    public Connexion(int identifiantConnexion, Etat etat) {
        this.identifiantConnexion = identifiantConnexion;
        this.etat = etat;
        this.adresseSource = RANDOM.nextInt(MAX_ADRESSE);
        this.adresseDestination = RANDOM.nextInt(MAX_ADRESSE);
    }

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
