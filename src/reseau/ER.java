package reseau;

import model.*;
import java.util.*;
import java.io.*;


public class ER {
    private BufferedReader deET;
    private BufferedWriter versET;
    private BufferedWriter liaisonEcr;
    private BufferedWriter liaisonLect;
    private Map<Integer, Connexion> connexions;
    private int numeroConnexionActuel = 0;
    private Random random = new Random();

    public ER( String deETPath, String versETPath, String liaisonEcrPath, String liaisonLectPath ) throws IOException {
        deET = new BufferedReader(new FileReader(deETPath));
        versET = new BufferedWriter(new FileWriter(versETPath));
        liaisonEcr = new BufferedWriter(new FileWriter(liaisonEcrPath));
        liaisonLect = new BufferedWriter(new FileWriter(liaisonLectPath));
        connexions = new HashMap<>();
    }

    public void traitement() throws IOException{
        lireRequetes();
    }

    private void lireRequetes() throws IOException{
        String ligne;
        while((ligne = deET.readLine()) != null){
            if (ligne.startsWith("N_CONNECT.req")) traiterDemandeConnexion(ligne);
            else if (ligne.startsWith("N_DATA.req")) traiterDemandeDonnees(ligne);
            else if (ligne.startsWith("N_DISCONNECT.req")) traiterDemandeLiberation(ligne);
        }
    }

    private void traiterDemandeConnexion(String ligne) throws IOException{
        String[] parts = ligne.split(",");
        int identifiant = Integer.parseInt(parts[1]);
        int adresseSrc = Integer.parseInt(parts[2]);
        int adresseDest = Integer.parseInt(parts[3]);

        if ( adresseSrc % 19 == 0  ){
            liaisonEcr.write(identifiant + " : Aucune reponse (adresse source est multiple de 19 \n");
            liaisonLect.flush();
            return;
        }

        if ( adresseSrc % 13 == 0  ){
            Connexion c = new Connexion(identifiant, adresseSrc, adresseDest, Etat.REFUSEE);
            connexions.put(identifiant, c);
            Paquet refus = new Paquet(identifiant, Type.REFUS, adresseSrc, adresseDest);
            liaisonEcr.write(refus.toString() + "\n");
            liaisonLect.flush();
            versET.write("N_DISCONNECT.ind," + identifiant + "\n");
            versET.flush();
            liaisonLect.write(identifiant + " : REFUS\n");
            liaisonLect.flush();
            return;
        }

        int numeroConnexion = numeroConnexionActuel++;
        Connexion c = new Connexion(identifiant, adresseSrc, adresseDest, Etat.ETABLIE);
        connexions.put(identifiant, c);
        Paquet comm = new Paquet(numeroConnexion, Type.COMM, adresseSrc, adresseDest);
        liaisonEcr.write(comm.toString() + "\n");
        liaisonEcr.flush();
        versET.write("N_CONNECT.conf," + identifiant + "\n");
        versET.flush();
        liaisonLect.write(identifiant + " : COMM\n");
        liaisonLect.flush();
    }
}
