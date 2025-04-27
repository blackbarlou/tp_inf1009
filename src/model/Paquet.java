package model;

public class Paquet {
    public static final int TAILLE_MAX_DONNEES = 128;
    public int numeroConnexion;
    public Type type;
    public int adresseSource;
    public int adresseDestination;

    public byte[] donnees;      //donnee utilisateur
    public int p_s;             //numero de sequence (emission)
    public int p_r;             //numero du prochain attendu (reception)
    public boolean M;           // bit de segmentation
    public int raison;          //pour les paquets de liberation (1 ou 2)

    //constructeur par defaut pour eviter l'ambiguite entre les paquet de donnee et de controle,
    // on va initialiser le champ donnees a null
    public Paquet( int numeroConnexion, Type type, int adresseSource, int adresseDestination ) {
        this.numeroConnexion = numeroConnexion;
        this.type = type;
        this.adresseSource = adresseSource;
        this.adresseDestination = adresseDestination;
        donnees = null;
        p_s = -1;
        p_r = -1;
        M = false;
        //raison = 0;
    }

    // Constructeur avec données
    public Paquet(int numeroConnexion, Type type, int adresseSource, int adresseDestination,
                  byte[] donnees, int p_s, int p_r, boolean M) {
        this(numeroConnexion, type, adresseSource, adresseDestination);
        this.donnees = donnees;
        this.p_s = p_s;
        this.p_r = p_r;
        this.M = M;
    }

    // Constructeur pour libération avec raison
    public Paquet(int numeroConnexion, Type type, int adresseSource, int adresseDestination, int raison) {
        this(numeroConnexion, type, adresseSource, adresseDestination);
        this.raison = raison;
    }

    @Override
    public String toString() {
        return "Paquet{" +
                "conn=" + numeroConnexion +
                ", type='" + type + '\'' +
                ", src=" + adresseSource +
                ", dst=" + adresseDestination +
                ", ps=" + p_s +
                ", pr=" + p_r +
                ", M=" + M +
                ", raison=" + raison +
                '}';
    }
}
