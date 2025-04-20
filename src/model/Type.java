package model;

public enum Type {
    APPEL,  //Paquet d'appel pour etablir une connexion
    COMM,   //Paquet de confirmation de connexion
    REFUS,  //Paquet de refus de connexion
    DATA,   //Paquet de transfert de donnees
    ACK,    //Acquittement positif
    NACK,   //Acquittement negatif
    LIB;     // Paquet de liberation

    /**
     *permet de verifier si c'est un aquittement
     * @return retourne true si c'est un paquet de controle (ACK, NACK
     */
    public boolean isAquittement(){
        return this == ACK || this == NACK;
    }

    /**
     * permet de verifier si le paquet contient des donnee afin de controler la taille max de 128 et gerer la segmentation
     * @return retourne true si c'est une paquet de donnee false sinon
     */
    public boolean isData(){
        return this == DATA;
    }
}
