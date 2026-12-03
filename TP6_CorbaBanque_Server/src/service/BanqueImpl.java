package service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.omg.CORBA.BAD_OPERATION;
import org.omg.CORBA.BAD_PARAM;

import corbaBanque.Compte;
import corbaBanque.IBanqueRemotePOA;

/**
 * Servant CORBA : implementation concrete du service bancaire
 * (methodes de IBanqueRemoteOperations).
 */
public class BanqueImpl extends IBanqueRemotePOA {

    /** Taux de change : 1 Euro = 3.40 Dinars Tunisiens. */
    private static final double TAUX_EURO_DT = 3.40;

    private final Map<Integer, Compte> comptes = new ConcurrentHashMap<Integer, Compte>();

    @Override
    public synchronized void creerCompte(Compte cpte) {
        if (cpte == null) {
            throw new BAD_PARAM("Compte null");
        }
        if (comptes.containsKey(cpte.code)) {
            throw new BAD_OPERATION("Le compte " + cpte.code + " existe deja");
        }
        if (cpte.solde < 0) {
            throw new BAD_PARAM("La somme initiale doit etre positive");
        }
        comptes.put(cpte.code, new Compte(cpte.code, cpte.solde));
        System.out.println("[Serveur] Compte cree : code=" + cpte.code + ", solde=" + cpte.solde);
    }

    @Override
    public synchronized void verser(float mt, int code) {
        if (mt <= 0) {
            throw new BAD_PARAM("Le montant doit etre positif");
        }
        Compte c = trouver(code);
        c.solde += mt;
        System.out.println("[Serveur] Versement de " + mt + " sur le compte " + code + " -> solde=" + c.solde);
    }

    @Override
    public synchronized void retirer(float mt, int code) {
        if (mt <= 0) {
            throw new BAD_PARAM("Le montant doit etre positif");
        }
        Compte c = trouver(code);
        if (c.solde < mt) {
            throw new BAD_OPERATION("Solde insuffisant sur le compte " + code);
        }
        c.solde -= mt;
        System.out.println("[Serveur] Retrait de " + mt + " du compte " + code + " -> solde=" + c.solde);
    }

    @Override
    public synchronized Compte getCompte(int code) {
        Compte c = trouver(code);
        System.out.println("[Serveur] Consultation du compte " + code);
        return new Compte(c.code, c.solde);
    }

    @Override
    public synchronized Compte[] getComptes() {
        System.out.println("[Serveur] Consultation de la liste des comptes");
        return comptes.values().toArray(new Compte[0]);
    }

    @Override
    public double conversion(float mt) {
        System.out.println("[Serveur] Conversion de " + mt + " EUR en DT");
        return mt * TAUX_EURO_DT;
    }

    private Compte trouver(int code) {
        Compte c = comptes.get(code);
        if (c == null) {
            throw new BAD_PARAM("Compte introuvable : " + code);
        }
        return c;
    }
}
