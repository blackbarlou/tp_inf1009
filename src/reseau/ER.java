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

        if ( adresseSrc % 13 == 0 ){
            Connexion c = new Connexion(identifiant, adresseSrc, adresseDest, Etat.REFUSEE);
            connexions.put(identifiant, c);
            Paquet refus = new Paquet(identifiant, Type.REFUS, adresseSrc, adresseDest);
            refus.raison = 1 ;
            liaisonEcr.write(refus.toString() + "\n");
            liaisonLect.flush();
            versET.write("N_DISCONNECT.ind," + identifiant + "\n");
            versET.flush();
            liaisonLect.write(identifiant + " : REFUS\n");
            liaisonLect.flush();
            return;
        }
        if ( adresseSrc % 27 == 0 ){
            Connexion c = new Connexion(identifiant, adresseSrc, adresseDest, Etat.REFUSEE);
            connexions.put(identifiant, c);
            Paquet refus = new Paquet(identifiant, Type.REFUS, adresseSrc, adresseDest);
            refus.raison = 10 ;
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

    private void traiterDemandeDonnees(String ligne) throws IOException{
        String[] parts = ligne.split(",",3);
        int id = Integer.parseInt(parts[1]);
        String data = parts[2];

        Connexion c = connexions.get(id);
        if ( c!= null && c.etat == Etat.ETABLIE ){
            byte[] messageBytes = data.getBytes();
            int ps = 0;

            for (int i = 0; i < messageBytes.length; i += Paquet.TAILLE_MAX_DONNEES){
                int length = Math.min(Paquet.TAILLE_MAX_DONNEES,messageBytes.length - i);
                byte[] chunk = new byte[length];
                System.arraycopy(messageBytes, i, chunk, 0, length);
                boolean M = (i + length < messageBytes.length);

                Paquet p = new Paquet(c.numeroConnexion, Type.DATA, c.adresseSource, c.adresseDestination, chunk, ps, 0, M);
                liaisonEcr.write(p.toString() + "\n");
                liaisonEcr.flush();

                int tirage = random.nextInt(8);

                if (c.adresseSource % 15 == 0){
                    liaisonLect.write(c.numeroConnexion + " Aucun aquittement (adresse source est multiple de 15\n");
                } else if (p.p_s == tirage){
                    Paquet nack = new Paquet(c.numeroConnexion, Type.NACK, c.adresseDestination, c.adresseSource);
                    liaisonEcr.write(nack.toString() + "\n");
                    liaisonEcr.flush();
                    liaisonLect.write(c.numeroConnexion + ": NACK (numero de sequence ps = " + tirage + ")\n");
                } else {
                    Paquet ack = new Paquet(c.numeroConnexion, Type.ACK, c.adresseDestination, c.adresseSource);
                    liaisonEcr.write(ack.toString() + "\n");
                    liaisonEcr.flush();
                    liaisonLect.write(c.numeroConnexion + ": ACK (numero de sequence ps = " + tirage + ")\n");
                }
                liaisonLect.flush();
                ps = (ps + 1) % 8;
            }
        }
    }
    private void traiterDemandeLiberation(String ligne) throws IOException{
        int id = Integer.parseInt(ligne.split(",")[1]);
        Connexion c = connexions.get(id);
        if (c != null){
            Paquet p = new Paquet(c.numeroConnexion, Type.LIB, c.adresseSource, c.adresseDestination);
            liaisonEcr.write(p.toString() + "\n");
            liaisonEcr.flush();
            connexions.remove(id);
        }
    }
}
