package model;

import reseau.*;
import transport.*;
import java.io.*;


/**
 * Classe Main qui represente la classe d'entree de notre projet c'est a partir d'ici qu'on va tester noter code
 */
public class Main {
    public static void main(String[] args) throws IOException {

        try {
            //lancement du processus ET
            ET et = new ET("S_lec.txt", "S_ecr.txt", "versER.txt", "deER.txt");
            et.traitement();        //lit les demande de S_lect.txt, envoie vers ER

            //lancement du processus ER
            ER er = new ER("versER.txt", "deER.txt", "L_ecr.txt", "L_lec.txt");
            er.traitement();        //lit ce que ET a envoye, traite, et ecrit les paquets

            System.out.println("Fin de la simulation.");
            System.out.println("---> Resultat dans :");
            System.out.println("    - S_ecr.txt : Reponses cote application");
            System.out.println("    - L_ecr.txt : Paquets reseau generes");
            System.out.println("    - L_lec.txt : Reponses simulees (ACK/NACK");

        } catch (IOException e) {
            System.err.println(" Erreur : " + e.getMessage());
            e.printStackTrace();
        }


    }
}
