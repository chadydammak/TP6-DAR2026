package corbaServer;

import javax.naming.Context;
import javax.naming.InitialContext;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;

import service.BanqueImpl;

public class BanqueServer {

    public static void main(String[] args) {
        try {
            // a. Initialiser l'ORB
            ORB orb = ORB.init(args, null);

            // b. Recuperer le RootPOA et activer le POAManager
            POA rootPOA = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootPOA.the_POAManager().activate();

            // c. Configurer l'annuaire JNDI (lit src/jndi.properties)
            Context ctx = new InitialContext();

            // d. Creer le servant
            BanqueImpl od = new BanqueImpl();

            // e. Publier la reference de l'objet distant dans l'annuaire
            ctx.rebind("BK", rootPOA.servant_to_reference(od));
            System.out.println("Serveur Banque CORBA demarre : objet publie sous le nom \"BK\"");

            // f. Mettre l'ORB en attente des requetes clients
            orb.run();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
