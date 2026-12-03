package corbaClient;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.omg.CORBA.SystemException;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemote;
import corbaBanque.IBanqueRemoteHelper;

public class BanqueClient {

    public static void main(String[] args) {
        try {
            // a. Recuperer les proprietes de l'annuaire JNDI (src/jndi.properties)
            Context ctx = new InitialContext();

            // b. Recuperer la reference de l'objet distant
            Object ref = ctx.lookup("BK");

            // c. Convertir la reference en IBanqueRemote (Stub) via narrow
            IBanqueRemote stub = IBanqueRemoteHelper.narrow((org.omg.CORBA.Object) ref);

            // d. Appels distants des methodes du service bancaire
            System.out.println("=== Creation de comptes ===");
            stub.creerCompte(new Compte(1, 1000f));
            stub.creerCompte(new Compte(2, 2500f));
            stub.creerCompte(new Compte(3, 500f));
            afficherComptes(stub);

            System.out.println("\n=== Versement de 300 sur le compte 1 ===");
            stub.verser(300f, 1);
            afficher(stub.getCompte(1));

            System.out.println("\n=== Retrait de 700 du compte 2 ===");
            stub.retirer(700f, 2);
            afficher(stub.getCompte(2));

            System.out.println("\n=== Retrait de 10000 du compte 3 (doit echouer) ===");
            try {
                stub.retirer(10000f, 3);
            } catch (SystemException e) {
                System.out.println("Erreur attendue : " + e.getMessage());
            }

            System.out.println("\n=== Consultation du compte 3 ===");
            afficher(stub.getCompte(3));

            System.out.println("\n=== Liste de tous les comptes ===");
            afficherComptes(stub);

            System.out.println("\n=== Conversion Euro -> Dinar Tunisien ===");
            float mt = 100f;
            System.out.println(mt + " EUR = " + stub.conversion(mt) + " DT");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void afficher(Compte c) {
        System.out.println("Compte [code=" + c.code + ", solde=" + c.solde + "]");
    }

    private static void afficherComptes(IBanqueRemote stub) {
        for (Compte c : stub.getComptes()) {
            afficher(c);
        }
    }
}
