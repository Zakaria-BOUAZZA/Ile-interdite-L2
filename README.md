Zakaria BOUAZZA
Abderrahmene BEN MESSAOUD
Groupe 3


I - Introduction

Pour introduire ce README, pour ce projet nous avons misé sur la simplicité et la robustesse du code. Nous avons aussi apporté nos touches de créativité notamment avec l'habillage graphique... Nous nous sommes réparti le travail équitablement de sorte à ne pas prendre du retard sur le projet. Nous avons aussi veillé à respecter le modèle-vue-controleur (MVC) dans notre projet.

Des tests que nous avons ajouté nous on particulièrement aidés à trouver rapidement les problèmes que l'on rencontrait quand on changait du code à l'intérieur d'une méthode par exemple.



II - Modèle

Tout d'abord, en ce qui concerne le modèle, nous avons placé des cases (6x6 au total). Chaque case possède une coordonnée x et y (= indices de la case dans le tableau répértoriant toutes les cases). On peut savoir dans quel état (sèche, inondée ou submergée) est une case à l'aide de 2 de ses attributs inondee et submergee. 

Nous avons rajouté 2 enum. Le 1er TypeCase pour savoir si la case est basique, un temple ou un héliport. Et un 2ème TypeArtefact pour savoir dans le cas où la case est un temple de feu, terre,... Ce 2ème enum est aussi utilisé pour les joueurs pour déterminer les types d'artefacts et clefs qu'ils possèdent.

Ensuite nous avons fait en sorte que le jeu puisse supporter de 1 à 4 joueurs. Pour ce faire, nous avons rajouté un tableau joueurs dans la classe Modele répértoriant tout les joueurs qu'on souhaite avoir. Chaque joueur possède un attribut de type Case qui correspond à la case où il se trouve. Nous avons aussi rajouté toutes les possessions que le joueur peu avoir (clés, artefacts, ...). Le programme sait quel est le joueur qui est entrain de jouer à l'aide d'un attribut tour dans la classe Modele qui correspond à l'indice du joueur concerné dans le tableau répértoriant les joueurs. 

Enfin pour cette partie, dans la classe Modele nous avons pris soin de coder 2 méthodes victoire() et perte() qui vérifient à chaque fois les conditions d'échec ou de victoire.



III - Commandes

Pour les mouvements des joueurs, nous avons choisi de les actionner avec les 4 touches directionnelles du clavier à l'aide d'un keyListener.

Ensuite, nous avons rajouté divers boutons (JButton) :
            - Fin de tour -> met fin au tour du joueur courant et déclenche aléatoirement une montée des eaux sur 3 cases
                             aléatoires du plateau soit cherche une clé pour le donner au joueur soit ne rien faire
            - Récupérer un artefact -> le joueur récupére un artefact s'il possède la clé et se trouve sur le temple associé.
            - Assécher -> le joueur peut assécher la zone sur laquelle il se trouve ou une zone adjacente si elle n'est toujours
                          pas submergée



IV - Habillage graphique

Tout d'abord nous avons eu l'idée de créer toute les images des cases (incluant les temples et l'héliport), des artefacts, des clefs et des joueurs.

Pour l'affichage des cases nous avons crée nos images nous même sur Canva. Chaque case s'est vu attribuée un String via un attribut image contenant 2 chiffres : le 1er pour identifier l'image (image n°1 par exemple) et le 2ème pour identifier l'état où elle se trouve (inondée,...). Chaque image de case est présente 3 fois dans l'ensemble d'image que l'on utilise pour représenter la case sèche, inondée et submergée. Pour les cases spéciales comme les temples ou l'héliport, nous avons récupéré uniquement le 2ème chiffre du String pour l'état de la case + la suite du nom de l'image (2_Temple_de_feu par exemple qui est submergé). Voici les chiffres représentant l'état d'une case : - 0 = sèche                                        
                                          - 1 = inondée
                                          - 2 = submergée

Ensuite, les artefacts et clefs que peut posséder le joueur on aussi étés faites sur Canva.

Pour les joueurs, nous avons trouvé une façon originale de les représenter : 1 crocodile, 1 frite, 1 balle de golf et 1 hamster.
Pour représenter le joueur qui est entrain de jouer son tour, un V en vert est posée sur le joueur.

Enfin, nous avons rajouter des indications avec des drawString pour savoir quel joueur est à son tour, le nombre d'actions restantes, ...

Nous avons crée 2 affichages de fin : 1 pour la vicctoire et 1 pour la défaite.



V - Bonus

Nous avons choisi de rajouter un bonus dans notre jeu qui est les actions spéciales car selon nous elles pourraient aider le jeu à devenir un peu plus facile étant donné sa grande difficulté.

Pour commencer, nous avons rajouter la possibilité de séléctionner une case en cliquant dessus : un encadré noir se place autour de la case concernée.

Ensuite, nous avons étendu l'action du bouton fin de tour pour rajouter la possibilité de donner une action spéciale (1 sac de sable ou 1 hélicoptère). L'affichage montre au joueur qui a le tour combien de ces 2 types d'actions spéciales lui reste-t-il.

Le joueur à la possibilité de sauver ses amis présent sur la même case que lui. La question lui est posée dans l'affichage et l'utilisateur doit répondre par oui ou par non en appuyant sur 1 des deux boutons.

Après avoir séléctionné une case non submergé, le joueur peut assécher ou s'envoler vers cette zone en cliquant sur les boutons respectifs s'il lui reste biensur 1 action spéciale (1 sac de sable ou 1 hélicoptère en fonction du choix de l'utilisateur).