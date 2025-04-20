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
        lireDemande();
        lireReponse();
    }

    /**cette methode lit le fichier S_lect.txt envoie les demandes a la primitive ER pour
     * traitement et recoit les resultat
     */
    private void lireDemande() throws IOException {
        String ligne;
        while ((ligne = sLect.readLine()) != null) {
            if (ligne.startsWith("N_CONNECT.req")) {
                envoyerDemandeConnexion(ligne);
            } else if (ligne.startsWith("N_DATA.req")) {
                envoyerDemandeDonnees(ligne);
            } else if (ligne.startsWith("N_DISCONNECT.req")) {
                envoyerDemandeLiberation(ligne);
            }
        }
    }


    private void envoyerDemandeConnexion(String ligne) throws IOException {
        String[] parts = ligne.split(",");
        Connexion c = new Connexion(compteurIdConnexion, Etat.EN_ATTENTE);
        connexions.put(compteurIdConnexion, c);
        versER.write("N_CONNECT.req," + compteurIdConnexion + "," + c.adresseSource + "," + c.adresseDestination + "\n");
        versER.flush();
        compteurIdConnexion++;
    }


    private void envoyerDemandeDonnees(String ligne) throws IOException {
        String[] parts = ligne.split(",", 3);
        int id = Integer.parseInt(parts[1]);
        String message = parts[2];
        versER.write("N_DATA.req," + id + "," + message + "\n");
        versER.flush();
    }

    private void envoyerDemandeLiberation(String ligne) throws IOException {
        String[] parts = ligne.split(",");
        int id = Integer.parseInt(parts[1]);
        versER.write("N_DISCONNECT.req," + id + "\n");
        versER.flush();
        connexions.remove(id);
        sEcr.write("Connexion " + id + " libérée.\n");
        sEcr.flush();
    }

    private void lireReponse() throws IOException {
        String ligne;
        while ((ligne = deER.readLine()) != null) {
            if (ligne.startsWith("N_CONNECT.conf")) traiterConfirmationConnexion(ligne);
            else if (ligne.startsWith("N_DISCONNECT.ind")) traiterIndicationDeconnexion(ligne);
        }
    }

    //cas d'une connexion acceptee
    private void traiterConfirmationConnexion(String ligne) throws IOException {
        int id = Integer.parseInt(ligne.split(",")[1]);
        Connexion c = connexions.get(id);
        if (c != null) {
            c.etat = Etat.ETABLIE;
            sEcr.write("Connexion " + id + " établie.\n");
            sEcr.flush();
        }
    }

    //cas d'une connexion refusee
    private void traiterIndicationDeconnexion(String ligne) throws IOException {
        int id = Integer.parseInt(ligne.split(",")[1]);
        Connexion c = connexions.get(id);
        if (c != null) {
            c.etat = Etat.REFUSEE;
            sEcr.write("Connexion " + id + " refusée.\n");
            sEcr.flush();
        }
    }
}
