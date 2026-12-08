Nom & Prenom : Marwa Zerouali
Module : Jakarta EE / JEE
TP4 -JDBC
-----------------------------------------------------
Question 1
--Classes modifiees ou ajoutees : ProduitDao, ProduitDaoMemoire, ProduitDaoJdbc, VenteDao, VenteDaoJdbc, FabriqueConnexion, DonneesException, ContrainteException, StockInsuffisantException, AppInitListener, ProduitServlet, VenteServlet, list.jsp, erreur-bd.jsp et web.xml
--elements restes identiques : les vues JSP principales (login.jsp, dashboard.jsp, etc.), AuthFilter et la logique HTTP globale restent inchanges
--Interet du MVC et de l'interface DAO : le modele MVC isole l'acces aux donnees du controleur et des vues, tandis que l'interface DAO permet de remplacer l'implementation en memoire par JDBC (ou de modifier la source de connexion) sans casser le reste de l'application
-----------------------------------------------------------
Question 2
Pourquoi pas ORDER BY ? : un parametre prepare (?) represente une valeur litterale (chaine, nombre, date), pas un identifiant SQL comme un nom de colonne ou un sens de tri (ASC / DESC)

Protection contre l'injection via tri : utilisation d'une liste blanche stricte (switch ou if explicite) associant chaque valeur autorisee (nom, prix, prix_desc, stock, avec nom par defaut) a une clause ORDER BY codee en dur dans le code Java

Test de ' OR '1'='1 : la recherche utilise un PreparedStatement avec LIKE ?, donc ' OR '1'='1 est traite comme du texte litteral et non comme une condition SQL OR 1=1. Aucun produit ne contenant cette chaine, la liste retournee est vide et aucune injection n'a lieu
------------------------------------------------------------
Question 3
(a) Avec la transaction (setAutoCommit(false) + rollback()) : l'echec de l'INSERT sur ventes declenche un rollback(), ce qui annule la diminution du stock ; le stock reste donc inchange

(b) Sans setAutoCommit(false) (autocommit actif) : la mise a jour du stock est validee immediatement avant l'erreur d'insertion, donc le stock diminue alors qu'aucune vente n'est enregistree

Conclusion : une vente regroupe deux ecritures interdependantes qui doivent suivre la regle du ' tout ou rien ' pour garder une base coherente
---------------------------------------------------------------
Question 4
Enregistrer prix_unitaire dans vente fige le prix reel au moment de l'achat : si le prix du produit change plus tard dans produit (promotion, hausse ou baisse), l'historique et les totaux des anciennes ventes restent exacts