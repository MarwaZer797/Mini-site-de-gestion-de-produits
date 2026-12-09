Compte Rendu — TP 5 : Jakarta EE 
Nom et Prénom : Marwa Zerouali
---------------------------------------------------------
Question 1 

Si on instancie directement new CatalogueService(), on crée un simple objet Java (POJO) hors du contrôle du conteneur EJB (TomEE), ce qui entraîne plusieurs conséquences :

Absence d'injection de dépendances : Les champs annotés @Inject (ProduitDao et VenteDao) restent null, provoquant une NullPointerException dès le premier appel métier.

Absence de gestion transactionnelle (JTA) : Le proxy EJB n'est pas utilisé ; aucune transaction déclarative n'est démarrée, validée (commit) ni annulée (rollback) automatiquement.

Perte des services du conteneur : Aucun pooling d'instances @Stateless, aucune gestion d'accès concurrents ni prise en compte d'annotations comme @ApplicationException
------------------------------------------------------------
Question 2 : 

Comparaison et disparition de commit / rollback :

Au TP 4, VenteDaoJdbc.vendre gérait manuellement la transaction via JDBC (conn.setAutoCommit(false), conn.commit(), conn.rollback() dans un bloc try/catch) sur une seule connexion.

Au TP 5, VenteService.vendre est une méthode d'un EJB @Stateless dont les transactions sont déclaratives (par défaut TransactionAttributeType.REQUIRED). C'est désormais le conteneur EJB / gestionnaire de transactions JTA qui démarre la transaction à l'entrée de vendre(), fait le commit si la méthode se termine normalement, et déclenche le rollback en cas d'exception (ex. StockInsuffisantException)
--------------------------------------------------------------
Question 3 : 

1. Exception reçue sans @ApplicationException :

RegleMetierException (et sa sous-classe StockInsuffisantException) est une exception non vérifiée (RuntimeException).

Sans @ApplicationException, le conteneur EJB la traite comme une exception système : il annule la transaction (rollback), détruit l'instance du bean et enveloppe l'exception dans une jakarta.ejb.EJBException (ou EJBTransactionRolledbackException), qui est reçue par la servlet au lieu de StockInsuffisantException directement.

2. Si StockInsuffisantException était une exception vérifiée (extends Exception) non annotée :

En EJB, une exception vérifiée non annotée @ApplicationException est considérée comme une exception applicative qui ne déclenche PAS le rollback par défaut (rollback = false implicite).

Lors de la commande d'un panier de plusieurs produits (par exemple 1 « Souris » en stock et 50 « Clavier » en rupture), la vente de la « Souris » serait validée (commit) en base de données (stock diminué et ligne enregistrée dans vente) alors que celle du « Clavier » échouerait : la commande ne serait plus atomique et laisserait la base dans un état incohérent
-----------------------------------------------------------------------
Question 4 

Une Servlet est instanciée une seule fois par le conteneur web et partagée entre tous les utilisateurs concurrents, alors que PanierService est un EJB @Stateful qui conserve un état conversationnel propre à un seul client.

L'injecter dans un attribut d'instance de PanierServlet ferait que tous les utilisateurs partageraient le même panier (problème de concurrence et fuite de données entre utilisateurs) et empêcherait de gérer proprement son cycle de vie par session ou sa suppression après @Remove.

En effectuant une recherche JNDI (java:module/PanierService) une fois par utilisateur et en stockant la référence dans sa HttpSession, chaque utilisateur obtient sa propre instance de PanierService.

Vérification avec deux navigateurs différents :

En ouvrant deux navigateurs distincts simultanément (ou une fenêtre de navigation privée), chaque navigateur possède son propre cookie de session (JSESSIONID), donc sa propre HttpSession et sa propre instance @Stateful de PanierService : ajouter des articles dans un navigateur n'apparaît pas dans l'autre et les commandes restent totalement indépendantes

