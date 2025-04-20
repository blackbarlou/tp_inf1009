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
}
