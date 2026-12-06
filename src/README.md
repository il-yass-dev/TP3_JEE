# Boutique – TP 4 : Persistance JDBC

Mini-site de gestion de produits (Jakarta EE, Servlets/JSP, Tomcat 10.1) – suite du TP 3.
Les produits ne sont plus stockés dans une `Map` mais dans une base de données via **JDBC**.

> Université Mohammed Premier – ENIAD Berkane – GINF2 – Pr. Hayat OUADI

## Fonctionnalités

- CRUD des produits (ajout, modification, suppression)
- Recherche par nom (`LIKE`) et tri : `nom`, `prix`, `prix_desc`, `stock`
- Vente d'un produit avec **transaction** (baisse du stock + ligne dans `vente`)
- Gestion des erreurs : `DonneesException`, `ContrainteException`, `StockInsuffisantException`, page `erreur-bd.jsp`
- Authentification via `AuthFilter` (`/produits`, `/ventes`)

## Architecture (MVC)

```
src/main/java
├── dao/        ProduitDao (interface), ProduitDaoMemoire, ProduitDaoJdbc,
│               VenteDao, VenteDaoJdbc, FabriqueConnexion
├── model/      Produit, exceptions métier
├── filter/     AuthFilter
├── listener/   AppInitListener (choix de l'implémentation du DAO)
└── ...         Servlets : ProduitServlet, VenteServlet, login
src/main/webapp
├── WEB-INF/views/   JSP (list.jsp, erreur-bd.jsp, ...)
└── WEB-INF/web.xml
```

Passer de la mémoire à la base ne change qu'une ligne dans `AppInitListener`
(`ProduitDaoMemoire` → `ProduitDaoJdbc`) grâce à l'interface `ProduitDao`.

## Prérequis

- JDK 17+ (testé avec JavaSE-25 sous Eclipse)
- Apache Tomcat 10.1
- Maven
- Un SGBD (PostgreSQL ou MySQL) avec le pilote JDBC correspondant dans le `pom.xml`

## Installation

1. **Cloner le dépôt**
   ```bash
   git clone <url-du-depot>
   cd Boutique
   ```
2. **Créer la base** : exécuter le script SQL du TP (base `boutique`, utilisateur `boutique`,
   tables `produit` et `vente`, données de test).
3. **Configurer la connexion** : copier le fichier d'exemple puis l'adapter.
   ```bash
   cp src/main/resources/db.properties.example src/main/resources/db.properties
   ```
   ```properties
   db.url=jdbc:postgresql://localhost:5432/boutique
   db.utilisateur=boutique
   db.motDePasse=boutique
   ```
   `db.properties` est dans le `.gitignore` : **ne jamais le commiter**.
4. **Lancer** : importer le projet dans Eclipse (Maven project), l'ajouter à Tomcat 10.1 et démarrer.
   Application : `http://localhost:8080/Boutique/produits`

## Tests à réaliser

1. Ajouter / modifier / supprimer un produit, redémarrer Tomcat : les données persistent
2. L'id affiché correspond à celui de la base
3. Nom avec accents (« Écouteurs ») correctement enregistré
4. Recherche `sou` → « Souris » ; tri par prix croissant/décroissant
5. Recherche `' OR '1'='1` et `/produits?tri=nom;DROP TABLE produit` → aucun effet
6. Vendre 2 « Laptop » → stock 5 → 3, une ligne dans `vente`
7. Vendre 10 « Laptop » → « stock insuffisant », base inchangée
8. Supprimer un produit déjà vendu → message clair (pas de page d'exception)
9. Arrêter la base puis ouvrir `/produits` → `erreur-bd.jsp`

## Points techniques

- `PreparedStatement` + try-with-resources partout, colonnes nommées (pas de `SELECT *`)
- Tri : un `?` ne peut pas remplacer un nom de colonne → **liste blanche** des valeurs de `tri`
- `RETURN_GENERATED_KEYS` pour récupérer l'id généré
- Vente : une seule connexion, `setAutoCommit(false)`, `commit()` / `rollback()`
- `prix_unitaire` recopié dans `vente` pour conserver l'historique si le prix du produit change

## Auteur

<OUAFI ILIYASS> – GINF2 – ENIAD Berkane
