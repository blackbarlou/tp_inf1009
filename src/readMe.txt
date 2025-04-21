Si vous rencontrez un probleme du genre No such file or directory, c'est peut etre a cause des extension des fichier
pour corriger cela, j'ai generer automatiquement un fichier qui porte le meme nom que le fichier d'entrer
ou est present les instructions du traitement a savoir S_lect.txt
remplacer le corps du main par ceci

<<<
    File testFile = new File("S_lec.txt");
    if (!testFile.exists()) {
        System.out.println("Fichier S_lec.txt introuvable ! Création manuelle...");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(testFile))) {
            bw.write("N_CONNECT.req,-1,-1\n");
            bw.write("N_DATA.req,0,Ceci est un message test.\n");
            bw.write("N_DISCONNECT.req,0\n");
        }
    }

>>>

une fois le fichier generee vous pouvez remplacer le contenu du fichier par ce
ce dont vous avez besoin pour faire le test.