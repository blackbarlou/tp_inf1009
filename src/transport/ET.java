package transport;

import java.util.*;
import java.io.*;
import model.*;
public class ET {
    private BufferedReader sLect;       // lecture avec la couche superieur (S_lec.txt)
    private BufferedWriter sEcr;        // ecriture vers la couche superieur (S_ecr.txt)
    private BufferedWriter versER;      // communication avec ER
    private BufferedReader deER;
    private HashMap<Integer, Connexion> connexions;
    private int compteurIdConnexion = 0;
    public ET(String sLectPath, String sEcrPath, String versERPath, String deERPath) throws IOException {
        sLect = new BufferedReader(new FileReader(sLectPath));
        sEcr = new BufferedWriter(new FileWriter(sEcrPath));
        versER = new BufferedWriter(new FileWriter(versERPath));
        deER = new BufferedReader(new FileReader(deERPath));
        connexions = new HashMap<>();
    }

    public void traitement() throws IOException {
        traiterDemandesSuperieurs();
        traiterReponsesER();
    }

    private void traiterDemandesSuperieurs() throws IOException {
        String ligne;
        while ((ligne = sLect.readLine()) != null) {
            if (ligne.startsWith("N_CONNECT.req")) {
                traiterDemandeConnexion(ligne);
            } else if (ligne.startsWith("N_DATA.req")) {
                traiterDemandeDonnees(ligne);
            } else if (ligne.startsWith("N_DISCONNECT.req")) {
                traiterDemandeLiberation(ligne);
            }
        }
    }

    private void traiterDemandeConnexion(String ligne) throws IOException {
        String[] parties = ligne.split(",");
        int adresseSource = Integer.parseInt(parties[1]);
        int adresseDest = Integer.parseInt(parties[2]);
        int identifiant = compteurIdConnexion++;

        Connexion c = new Connexion(identifiant, adresseSource, adresseDest, Etat.EN_ATTENTE );
        connexions.put(identifiant, c);

        versER.write("N_CONNECT.req," + identifiant + "," + adresseSource + "," + adresseDest + "\n");
        versER.flush();
    }

    private void traiterDemandeDonnees(String ligne) throws IOException {
        String[] parties = ligne.split(",",3);
        int id = Integer.parseInt(parties[1]);
        String data = parties[2];    //on decompose le message ligne par ligne

        //recherche de la connexion associee dans la table de hashage
        Connexion c = connexions.get(id);
        //on s'assure que la connexion a ete trouve et elle est bien etablie
        if (c != null && c.etat == Etat.ETABLIE) {
            byte [] messageBytes = data.getBytes(); //conversion de message texte en octets
            int ps = 0;     //initialisation du numero de sequence il commence a 0 et est incremente modulo 8

            for (int i = 0; i < messageBytes.length; i += Paquet.TAILLE_MAX_DONNEES) {
                int length = Math.min(Paquet.TAILLE_MAX_DONNEES, messageBytes.length - i);
                byte[] chunk = new byte[length];
                System.arraycopy(messageBytes, i, chunk, 0, length); //on copie le morceau de donnee de 128 (ou moins pour le dernier) et on le copie dans un morceau tableau chunk
                //definition du bit de segmentation M si ce n'est pas le dernier paquet alors true sinon false
                boolean M = (i + length < messageBytes.length);

                Paquet p = new Paquet(c.numeroConnexion, Type.DATA,
                        c.adresseSource, c.adresseDestination, chunk, ps, 0, M);

                versER.write(p.toString() + "\n");
                versER.flush();
                ps = (ps + 1) % 8;
            }
        }
    }
}
