# TP6 – Service Banque en CORBA

**Matière :** Développement d'applications réparties – LSI 3 (FSS, 2026-2027)
**Activité :** Implémenter des communications client-serveur via CORBA

## Objectif

Application distribuée client-serveur en Java (JDK 8) utilisant le middleware CORBA.
Le serveur gère des comptes bancaires (code, solde) et permet aux clients de :

- créer un compte avec une somme initiale ;
- verser une somme sur un compte ;
- retirer une somme d'un compte ;
- consulter un compte ;
- consulter la liste de tous les comptes ;
- convertir un montant d'Euro (€) en Dinar Tunisien (DT).

## Structure du dépôt

```
MeftehChedi_LSI3_DevAppReparties/
├── README.md
├── captures/                         <- imprimés écrans
├── TP6_CorbaBanque_Server/
│   ├── compile_idl.bat               <- idlj -fall -v Banque.idl
│   ├── lancer_annuaire.bat           <- tnameserv -ORBInitialPort 900
│   └── src/
│       ├── Banque.idl
│       ├── jndi.properties
│       ├── service/BanqueImpl.java   <- servant (hérite de IBanqueRemotePOA)
│       └── corbaServer/BanqueServer.java
└── TP6_CorbaBanque_Client/
    ├── compile_idl.bat
    └── src/
        ├── Banque.idl
        ├── jndi.properties
        └── corbaClient/BanqueClient.java
```

Le package `corbaBanque` (Stub, POA, Helper, Holder…) n'est pas versionné : il est généré par `idlj` à partir de `Banque.idl`.

## Étape 1 : Préparation de l'espace de travail

- Création du répertoire `MeftehChedi_LSI3_DevAppReparties` utilisé comme workspace Eclipse.
- Vérification du JDK : `java -version` et `idlj` doivent fonctionner (JDK 1.8 ; `idlj` et `tnameserv` n'existent plus à partir du JDK 11).

![Étape 1 - JDK](captures/etape1_jdk.png)

## Étape 2 : Serveur

### Interface IDL (`Banque.idl`)

```idl
module corbaBanque {
    struct Compte {
        long code;
        float solde;
    };
    typedef sequence<Compte> tabComptes;

    interface IBanqueRemote {
        void creerCompte(in Compte cpte);
        void verser(in float mt, in long code);
        void retirer(in float mt, in long code);
        Compte getCompte(in long code);
        tabComptes getComptes();
        double conversion(in float mt);
    };
};
```

### Compilation IDL

Dans `TP6_CorbaBanque_Server/src` :

```
idlj -fall -v Banque.idl
```

(ou double-clic sur `compile_idl.bat`, ou la configuration Eclipse *External Tools* « CompilationIDL »). Faire ensuite un **Refresh** du projet.

Fichiers générés dans `corbaBanque` : `Compte`, `CompteHelper`, `CompteHolder`, `tabComptesHelper`, `tabComptesHolder`, `IBanqueRemote`, `IBanqueRemoteOperations`, `IBanqueRemoteHelper`, `IBanqueRemoteHolder`, `IBanqueRemotePOA`, `_IBanqueRemoteStub`.

![Étape 2 - Compilation IDL](captures/etape2_idlj.png)

### Servant `service.BanqueImpl`

Hérite de `IBanqueRemotePOA` et implémente les méthodes de `IBanqueRemoteOperations`.
Les comptes sont stockés dans une `Map<Integer, Compte>`. Les erreurs (compte inexistant, solde insuffisant, montant négatif) sont remontées au client par des exceptions système CORBA (`BAD_PARAM`, `BAD_OPERATION`). Taux de conversion utilisé : **1 € = 3,40 DT**.

### `jndi.properties`

```
java.naming.factory.initial=com.sun.jndi.cosnaming.CNCtxFactory
java.naming.provider.url=iiop://localhost:900
```

### `corbaServer.BanqueServer`

1. initialise l'ORB ;
2. récupère le `RootPOA` et active son `POAManager` ;
3. crée le contexte JNDI (`new InitialContext()`) ;
4. crée le servant `BanqueImpl` ;
5. publie sa référence dans l'annuaire sous le nom `"BK"` (`ctx.rebind`) ;
6. met l'ORB en attente des requêtes (`orb.run()`).

![Étape 2 - Serveur](captures/etape2_serveur.png)

## Étape 3 : Client

- Projet `TP6_CorbaBanque_Client` avec une copie de `Banque.idl` et `jndi.properties` dans `src`.
- Compilation IDL identique à l'étape 2.
- `corbaClient.BanqueClient` :
  1. crée le contexte JNDI ;
  2. récupère la référence distante (`ctx.lookup("BK")`) ;
  3. la convertit en Stub via `IBanqueRemoteHelper.narrow(...)` ;
  4. teste toutes les méthodes : création, versement, retrait (dont un retrait refusé), consultation d'un compte, liste des comptes, conversion €→DT.

![Étape 3 - Client](captures/etape3_client.png)

## Étape 4 : Exécution

Respecter l'ordre suivant :

1. **Annuaire** : dans le dossier du projet serveur
   ```
   tnameserv -ORBInitialPort 900
   ```
   (ou `lancer_annuaire.bat`, ou la configuration Eclipse *External Tools* « tnserv »).
2. **Serveur** : exécuter `corbaServer.BanqueServer`.
3. **Client** : exécuter `corbaClient.BanqueClient`.

Sortie attendue côté client :

```
=== Creation de comptes ===
Compte [code=1, solde=1000.0]
Compte [code=2, solde=2500.0]
Compte [code=3, solde=500.0]

=== Versement de 300 sur le compte 1 ===
Compte [code=1, solde=1300.0]

=== Retrait de 700 du compte 2 ===
Compte [code=2, solde=1800.0]

=== Retrait de 10000 du compte 3 (doit echouer) ===
Erreur attendue : Solde insuffisant sur le compte 3

=== Consultation du compte 3 ===
Compte [code=3, solde=500.0]

=== Liste de tous les comptes ===
Compte [code=1, solde=1300.0]
Compte [code=2, solde=1800.0]
Compte [code=3, solde=500.0]

=== Conversion Euro -> Dinar Tunisien ===
100.0 EUR = 340.0 DT
```

> Remarque : le client crée les comptes 1, 2 et 3. Si on le relance sans redémarrer le serveur, la création échoue (« Le compte 1 existe deja ») ; il faut redémarrer le serveur entre deux exécutions.

![Étape 4 - Annuaire](captures/etape4_annuaire.png)
![Étape 4 - Exécution](captures/etape4_execution.png)

## Synthèse

CORBA permet de faire communiquer des objets distribués indépendamment du langage grâce à un contrat commun décrit en **IDL**. Le compilateur `idlj` produit, à partir de ce contrat, le **Stub** côté client (`_IBanqueRemoteStub`) et le squelette côté serveur (`IBanqueRemotePOA`). Côté serveur, l'**ORB** et le **POA** gèrent le cycle de vie du servant et l'acheminement des requêtes ; la référence de l'objet est publiée dans le **service de nommage** (`tnameserv`) accessible via **JNDI**. Le client retrouve cette référence par son nom, la convertit avec `narrow()` et appelle les méthodes distantes comme des méthodes locales ; les échanges passent par le protocole **IIOP**. Ce TP illustre ainsi la transparence de la localisation et la séparation entre l'interface (IDL) et son implémentation.
