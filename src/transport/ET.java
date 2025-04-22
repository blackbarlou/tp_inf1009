package transport;

import java.util.*;
import java.io.*;
import model.*;

/**
 * Class ET qui represente la primitive ET cette classe nous permet de simuler le fonctionnement de la couche transport
 * son role est de lire les requettes (de demande de service de connexion, ou de donnees) presente dans le fichier "S_lect.txt"
 * et transferer les demandes a la primitive ER pour traitement et traduit les reponses dans les fichier generes a savoir L_ecr.txt et L_lec.txt
 */
public class ET {
    private BufferedReader sLect;       // lecture avec la couche superieur (S_lec.txt)
    private BufferedWriter sEcr;        // ecriture vers la couche superieur (S_ecr.txt)
    private BufferedWriter versER;      // communication avec ER permet de transmetre les demande a ER
    private BufferedReader deER;        //communication avec ER permet de recevoir les resultats des requettes venant de ER
    private HashMap<Integer, Connexion> connexions;
    private int compteurIdConnexion = 0;

    public ET(String sLectPath, String sEcrPath, String versERPath, String deERPath) throws IOException {
        sLect = new BufferedReader(new FileReader(sLectPath));
        sEcr = new BufferedWriter(new FileWriter(sEcrPath));
        versER = new BufferedWriter(new FileWriter(versERPath));
        deER = new BufferedReader(new FileReader(deERPath));
        connexions = new HashMap<>();
    }

    /**
     * methode qui fait appel a deux methode lireDemande et lireReponse : cette methode permet de traiter les fichiers a savoir les requettes dans S_lect.txt et les transmettre
     * a la couche reseau pour traitement et lire les reponses provenant de la couche Reseau
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    public void traitement() throws IOException {
        lireDemande();
        lireReponse();
    }

    /**cette methode lit le fichier S_lect.txt fait appel a les methodes pour envoyer les demandes a la primitive ER pour
     *  envoyerDemandeConnexion ( demande de connexion : N_CONNECT.req)
     * envoyerDemandeDonnees (demande de donnees : N_DATA.req) et
     * envoyerDemandeLiberation (demande de liberation : N_DISCONNECT.req)
     *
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


    /**
     * une fois une demande de connexion transmise, une nouvelle connexion est cree et ajoutee a notre HashMap avec l'id de connexion et avec le statu en attente
     * l'adresse destination et source est generee aleatoirement et ces adresses seront traiter par la methode ER.traiterDemandeConnexion
     * @param ligne represente les informations liees a la demande de connexion
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    private void envoyerDemandeConnexion(String ligne) throws IOException {
        String[] parts = ligne.split(",");
        Connexion c = new Connexion(compteurIdConnexion, Etat.EN_ATTENTE);
        connexions.put(compteurIdConnexion, c);
        versER.write("N_CONNECT.req," + compteurIdConnexion + "," + c.adresseSource + "," + c.adresseDestination + "\n");
        versER.flush();
        compteurIdConnexion++;
    }


    /**
     * cette methode se charge d'envoyer les demande de donnee a la primite ER et celle ci se charge de generer des paquets
     * @param ligne : represente les informations liees a la demande de donnees
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    private void envoyerDemandeDonnees(String ligne) throws IOException {
        String[] parts = ligne.split(",", 3);
        int id = Integer.parseInt(parts[1]);
        String message = parts[2];
        versER.write("N_DATA.req," + id + "," + message + "\n");
        versER.flush();
    }

    /**
     * cette methode vehicule les demande de liberation vers ER et ER se charge de generer le paquet de liberation et la raison
     * @param ligne : represente les informations liees a la demande de donnees
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    private void envoyerDemandeLiberation(String ligne) throws IOException {
        String[] parts = ligne.split(",");
        int id = Integer.parseInt(parts[1]);
        versER.write("N_DISCONNECT.req," + id + "\n");
        versER.flush();
        connexions.remove(id);
        sEcr.write("Connexion " + id + " libérée.\n");
        sEcr.flush();
    }

    /**
     * cette methode lire le reponses provenant de la couche reseau a travers deER en cas de confirmation de connexion,
     * elle fait appel a la methode traiterConfirmationConnexion et en cas de refus elle appel la methode
     * traiterIndicationDeconnexion
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    private void lireReponse() throws IOException {
        String ligne;
        while ((ligne = deER.readLine()) != null) {
            if (ligne.startsWith("N_CONNECT.conf")) traiterConfirmationConnexion(ligne);
            else if (ligne.startsWith("N_DISCONNECT.ind")) traiterIndicationDeconnexion(ligne);
        }
    }

    /**
     * Cas d'une connexion confirmee cette methode recupe l'instance de la connexion a partir de son sachamt qu'il y a un mapping entre les deux dans notre HashMap
     * et fait passer l'etat de EN_ATTENTE a ETABLIE
     * @param ligne : represente l'id de la connexion
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
    private void traiterConfirmationConnexion(String ligne) throws IOException {
        int id = Integer.parseInt(ligne.split(",")[1]);
        Connexion c = connexions.get(id);
        if (c != null) {
            c.etat = Etat.ETABLIE;
            sEcr.write("Connexion " + id + " établie.\n");
            sEcr.flush();
        }
    }

    /**
     * Cas d'une connexion confirmee cette methode recupe l'instance de la connexion a partir de son sachamt qu'il y a un mapping entre les deux dans notre HashMap
     * et fait passer l'etat de EN_ATTENTE a REFUSE
     * @param ligne : represente l'id de la connexion
     * @throws IOException : cette methode est succesptible de generer une execption dans le cas ou elle ne trouve pas le fihcier de lecture
     */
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
