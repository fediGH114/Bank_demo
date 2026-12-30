# Meridian Bank (demo)

Application de demonstration : Spring Boot 3, PostgreSQL, service SOAP de virement (Jakarta WS / Metro),
espace client et back-office administrateur.

## Lancer

Prerequis : JDK 25 (LTS) et Maven.

1. Demarrer PostgreSQL : `docker compose up -d`
2. Compiler : `mvn compile` (ou `mvn test` pour lancer les tests IBAN)
3. Demarrer : `mvn spring-boot:run`

Si PostgreSQL a deja ete initialise avec d'autres identifiants, recreer uniquement le
conteneur et son volume avec `docker compose down -v && docker compose up -d`. Cette
commande supprime les donnees locales de demonstration.

| Element | Adresse |
|---|---|
| Site | http://localhost:8080 |
| Service SOAP (WSDL) | http://localhost:8081/virement?wsdl |

La base est creee automatiquement au premier demarrage (`ddl-auto: update`).

## Comptes de demonstration

| Role | Identifiant | Mot de passe | Comptes |
|---|---|---|---|
| Administrateur | `admin` | `Admin#2026!` | - |
| Client | `amine` | `Amine#2026!` | Courant 5 000,00 EUR, Epargne 12 000,00 EUR |
| Client | `sarra` | `Sarra#2026!` | Courant 18 000,00 EUR |

IBAN externe valide pour tester un virement hors banque : `TN93 1400 1000 5555 6666 7777`.

## Scenarios

| Virement depuis fedi (courant) | Resultat |
|---|---|
| 1 250 EUR | Accepte, soldes mis a jour |
| 7 000 EUR | Solde insuffisant (solde 5 000, manque 2 000) |
| 15 000 EUR | Bloque par le plafond : en attente dans le back-office |

Dans le back-office, l'administrateur valide ou rejette les virements en attente.
Un virement valide est execute si le solde est suffisant a ce moment-la.

## Architecture

```
Navigateur --(session + CSRF)--> Controleurs Spring MVC
                                     |
                              TransferFacade
                                     |  SOAP (cle API ajoutee cote serveur)
                              VirementSoapClient --> :8081 VirementServiceImpl
                                                       |  AuditSecurityHandler (ApiKey, plafond 10 000)
                                                       v
                                                  TransferService --> PostgreSQL
```

- La cle API (`BANK-TOKEN-999` par defaut, variable `BANK_SOAP_APIKEY`) n'existe que cote serveur.
- `TransferService` debite et credite dans une seule transaction, avec verrou sur les comptes.
- Les classes `OrdreVirement`, `VirementService`, `SoldeInsuffisantException` et `AuditSecurityHandler`
  suivent l'enonce de l'examen.

## Limites (demo)

Pas de HTTPS, pas de limitation de tentatives de connexion, schema gere par Hibernate, aucune
conformite bancaire reelle.
