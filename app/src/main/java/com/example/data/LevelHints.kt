package com.example.data

import com.example.model.LevelDefinition

/**
 * Indices progressifs (jusqu'à 3 par niveau) pour guider la résolution
 * de chaque niveau de campagne sans tout dévoiler d'un coup.
 * - Indice 1 : intuition / observation clé.
 * - Indice 2 : structure d'états ou rôle des marqueurs G/T.
 * - Indice 3 : schéma concret de circuit.
 */
object LevelHints {

    val byLevelId: Map<String, List<String>> = mapOf(
        // ─────────────────────────────────────────────────────────────────────
        // Pack Génétique (11 niveaux originaux)
        // ─────────────────────────────────────────────────────────────────────
        "lvl_07_contains_ca" to listOf(
            "Le brin est validé dès que tu vois un C immédiatement suivi d'un A.",
            "Utilise deux états : « en recherche » et « vient de lire un C ».",
            "Depuis l'état « vient de lire C » : un A envoie vers la sortie, un C reste dans cet état, et la fin du brin rejette."
        ),
        "lvl_08_even_a" to listOf(
            "Le nombre de C n'a aucune importance : seule la parité des A compte.",
            "Alterne entre deux lignes : une ligne « A pairs » et une ligne « A impairs ».",
            "Sur chaque ligne, un C boucle sur la même ligne, un A fait basculer vers l'autre, et seule la sortie droite (fin du brin) de la ligne « pairs » va vers la sortie."
        ),
        "lvl_12_c_then_a" to listOf(
            "Contrairement à « CA » consécutifs, d'autres bases peuvent séparer le C et le A.",
            "Tant que tu n'as pas vu de C, ignore les A en bouclant sur le premier capteur C/A.",
            "Au premier C, passe sur un second capteur C/A : boucle sur les C, et au premier A file directement vers la sortie."
        ),
        "lvl_15_binary_4" to listOf(
            "En binaire (C=1, A=0), un nombre est multiple de 4 s'il vaut 0 (« A ») ou finit par « AA ». Attention : le brin vide doit être rejeté.",
            "Mémorise les deux dernières bases lues (ou le nombre de A consécutifs vus à la fin).",
            "Gère le cas d'un seul A vers la sortie ; sinon construis 3 états : « vu autre », « finit par A », « finit par AA ». Seul l'état « finit par AA » envoie la fin de brin vers la sortie."
        ),
        "lvl_17_both_ca" to listOf(
            "Dès que le brin contient un C et un A dans n'importe quel ordre, il est accepté.",
            "Après la toute première base lue, tu sais exactement quelle base il te manque encore.",
            "Sur le premier capteur C/A : si tu lis C, va vers un capteur qui attend A (boucle sur C, sortie sur A) ; si tu lis A, fais l'inverse symétrique."
        ),
        "lvl_18_wrap_c" to listOf(
            "La première base doit impérativement être C (le brin vide et un brin commençant par A sont rejetés).",
            "Le cas d'un seul « C » est valide : il commence et finit par C.",
            "Au départ, exige un C et entre dans l'état « dernière base = C ». Si la fin du brin arrive ici, accepte ; un C y reste ; un A bascule vers « dernière base = A » (qui rejette en fin de brin)."
        ),
        "lvl_19_even_len" to listOf(
            "La couleur des bases ne compte pas ici, seulement le nombre total de lectures.",
            "Il suffit de deux capteurs C/A qui se renvoient le brin l'un à l'autre à chaque base lue.",
            "Relie les sorties C et A du capteur « pair » vers le capteur « impair », et inversement. Branche uniquement la sortie droite (brin vide) du capteur « pair » vers la sortie."
        ),
        "lvl_20_four_base_gt" to listOf(
            "Le brin doit contenir au moins un G et aucun T ; les bases C et A sont neutres.",
            "Enchaîne un capteur C/A (qui boucle sur C et A) avec un capteur G/T : un capteur C/A laisse passer G, T et le vide tout droit sans les consommer.",
            "Utilise deux couples (C/A + G/T) : avant d'avoir vu G, T rejette et G passe au second couple ; après avoir vu G, T rejette, G boucle, et seule la sortie droite du G/T (brin vide) accepte."
        ),
        "lvl_21_flip_first" to listOf(
            "L'entrée ne contient que des C et des A : la base G est libre comme marqueur de fin.",
            "Lis d'abord la toute première base, inverse-la (C→écris A, A→écris C), puis pose un marqueur G à l'arrière du brin.",
            "Boucle ensuite avec un capteur C/A en réécrivant C→C et A→A. À la sortie droite, lis et retire le G avec un capteur G/T puis va vers la sortie."
        ),
        "lvl_22_no_triple" to listOf(
            "Tu n'as besoin de retenir que les deux dernières bases identiques consécutives.",
            "Crée deux petites chaînes symétriques : une pour « 1 C puis 2 C », et une pour « 1 A puis 2 A ».",
            "Depuis « 2 C », lire un 3e C rejette ; lire un A bascule vers « 1 A ». Toutes les sorties droites (fin de brin) des états valides mènent vers la sortie."
        ),
        "lvl_23_complement" to listOf(
            "Il faut transformer chaque base dans l'ordre (C↔G, A↔T) sans perdre sa position dans le brin.",
            "Comme l'entrée peut contenir les 4 bases C, A, G et T, un simple marqueur unique risque de se confondre avec une vraie base.",
            "Encadre le brin avec un motif sentinelle rare (ou code chaque base en paires) avant de lancer la boucle qui remplace C→G, G→C, A→T et T→A."
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Classique Manufactoria (31 niveaux)
        // ─────────────────────────────────────────────────────────────────────
        "cl_01_robotoast" to listOf(
            "Aucun capteur n'est nécessaire : tous les brins doivent atteindre la sortie.",
            "Trace simplement une ligne droite de convoyeurs de l'entrée jusqu'à la sortie."
        ),
        "cl_02_robocoffee" to listOf(
            "Il suffit de regarder la toute première base lue.",
            "Place un capteur C/A sous l'entrée et relie uniquement sa branche C vers la sortie."
        ),
        "cl_03_robolamp" to listOf(
            "Les bases A ne changent pas le compte des C : elles doivent simplement reboucler sur le capteur actuel.",
            "Aligne trois capteurs C/A en cascade, un pour chaque C attendu.",
            "Après avoir traversé les 3 branches C, envoie le brin directement vers la sortie sans même lire la suite."
        ),
        "cl_04_robofish" to listOf(
            "Tant que tu lis des C, le brin reste valide ; le moindre A le condamne.",
            "Boucle la branche C sur le même capteur C/A, laisse la branche A sans connexion, et relie la sortie droite (brin vide) vers la sortie."
        ),
        "cl_05_robobugs" to listOf(
            "Un brin de 0 ou 1 base alterne déjà strictement : accepte-le directement.",
            "Après la première base, souviens-toi de la base que tu dois lire ensuite.",
            "Sur deux capteurs C/A : « attend C » accepte la fin de brin et envoie C vers « attend A » ; « attend A » accepte la fin de brin et envoie A vers « attend C »."
        ),
        "cl_06_robocats" to listOf(
            "Garde en mémoire combien de C consécutifs tu viens de lire (0, 1 ou au moins 2).",
            "Tout A te ramène instantanément à l'état « 0 C ».",
            "Seule la sortie droite (fin de brin) de l'état « au moins 2 C » est reliée à la sortie ; un C supplémentaire depuis cet état y boucle."
        ),
        "cl_07_robobears" to listOf(
            "Mémorise la toute première base lue en choisissant entre deux branches symétriques : « commencé par C » et « commencé par A ».",
            "Si le brin est vide ou n'a qu'une seule base, la première et la dernière sont trivialement égales : accepte.",
            "Dans la moitié « commencé par C », maintiens deux états : « finit par C » (accepte en fin de brin) et « finit par A » (rejette en fin de brin). Fais le miroir pour « commencé par A »."
        ),
        "cl_08_rccars" to listOf(
            "Le convoyeur agit comme une file (FIFO) : ce que tu écris part tout à l'arrière du brin.",
            "Si le brin est vide, sors directement. Sinon lis une seule fois la première base.",
            "Branche C → écris C puis va vers la sortie ; branche A → écris A puis va vers la sortie. C'est tout !"
        ),
        "cl_09_robocars" to listOf(
            "Seules les bases C et A existent en entrée : les nouvelles bases G et T servent à la fois de résultat et de repère de fin.",
            "Place un marqueur T (ou G) à la fin du brin avant de commencer ? Encore plus simple : ajoute G ou T uniquement en lisant C et A, mais comment savoir quand t'arrêter ?",
            "Utilise un capteur C/A : lorsqu'un brin ne contient plus ni C ni A, le capteur C/A emprunte sa sortie droite tout en laissant intactes les bases G et T déjà écrites ! Envoie C→écris G, A→écris T, et sortie droite→sortie."
        ),
        "cl_10_robostilts" to listOf(
            "Comme l'entrée ne contient que des C et des A, un G ajouté peut servir à la fois de préfixe et de repère de fin de tour.",
            "Écris G immédiatement après l'entrée, puis fais tourner tous les C et les A derrière lui grâce à un capteur C/A.",
            "Dès que le capteur C/A atteint le G, il emprunte sa sortie droite sans consommer le G : G est alors en tête du brin ! Ajoute simplement T à la fin et va vers la sortie."
        ),
        "cl_11_milidogs" to listOf(
            "Un nombre binaire (C=1, A=0) est impair si et seulement si sa dernière base est C.",
            "Maintiens deux états : « dernière base lue = A » (pair) et « dernière base lue = C » (impair).",
            "Boucle C sur l'état impair, A sur l'état pair, et connecte uniquement la sortie droite de l'état impair vers la sortie."
        ),
        "cl_12_soldiers" to listOf(
            "En binaire (C=1, A=0), multiplier par 8 revient à décaler de 3 bits vers la gauche.",
            "Il n'y a aucune lecture à faire : enchaîne simplement trois écritures à la suite.",
            "Place trois composants « Base A » en ligne entre l'entrée et la sortie."
        ),
        "cl_13_officers" to listOf(
            "Ajouter 1 en binaire se fait normalement de droite à gauche (du bit de poids faible au bit de poids fort).",
            "Astuce classique : inverse d'abord le brin à l'aide de G/T, ou traite la retenue en recopiant depuis la fin.",
            "Avec des marqueurs G (pour 1) et T (pour 0), retourne le brin en inversant l'ordre : parcours ensuite avec la retenue (T→écris C et finis ; G→écris A et continue la retenue ; fin→écris C), puis retourne une seconde fois."
        ),
        "cl_14_generals" to listOf(
            "Comme pour +1, soustraire 1 en binaire est très simple si l'on commence par le bit de poids faible.",
            "Inverse le brin, applique l'emprunt depuis la droite (0 devient 1 et propage l'emprunt ; 1 devient 0 et arrête l'emprunt), puis ré-inverse.",
            "Pense aussi à supprimer un éventuel zéro (A) superflu en tête après l'opération (sauf si le résultat vaut 0, c'est-à-dire « A »)."
        ),
        "cl_15_robotanks" to listOf(
            "Un entier binaire (C=1, A=0) est strictement supérieur à 15 (≥ 16) s'il possède au moins 5 bits significatifs à partir du premier C.",
            "Attention aux zéros non significatifs (A) en tête du brin : ignore-les d'abord !",
            "Boucle sur les A initiaux jusqu'au premier C. Dès que tu as lu ce C, il te suffit de compter s'il reste au moins 4 autres bases (C ou A) derrière lui !"
        ),
        "cl_16_robospies" to listOf(
            "En binaire (C=1, A=0), les puissances de 4 (1, 4, 16, 64…) s'écrivent un seul C suivi d'un nombre pair de A (éventuellement précédé de A initiaux).",
            "Ignore les A initiaux, exige exactement un C, puis vérifie la parité des A restants.",
            "Après le premier C, alterne entre deux capteurs C/A (« nb A pair » et « nb A impair ») : tout second C rejette, et seule la sortie droite du capteur « nb A pair » va vers la sortie."
        ),
        "cl_17_androids" to listOf(
            "Le brin vide est valide. Sinon il faut vérifier qu'il a la forme CⁿAⁿ sans jamais mélanger un C après un A.",
            "Utilise deux marqueurs : d'abord vérifie l'ordre C*A*, puis élimine un C et un A à chaque tour.",
            "Plus propre : réécris chaque C avec un marqueur ou utilise un capteur C/A pour rejeter tout C après A ; puis boucle en retirant un C au début et un A à la fin à l'aide d'un séparateur G/T jusqu'à ce que le brin soit vide."
        ),
        "cl_18_robochildren" to listOf(
            "Chaque fois que tu vois une paire (un C et un A), tu peux les annuler tous les deux.",
            "Garde un marqueur G pour marquer la fin d'un tour sur le brin : retire un C et un A par tour.",
            "En début de tour, pose G, lis la première base : si c'est C, cherche et supprime un A en recopiant tout le reste (si tu retombes sur G sans trouver de A, rejette). Fais pareil si tu lis A. Si tu lis directement G, accepte !"
        ),
        "cl_19_police" to listOf(
            "Comment trouver le milieu exact d'un brin de longueur paire sans connaître sa longueur ?",
            "Utilise un marqueur T (au milieu) ou G (aux extrémités) que tu déplaces vers le centre en consommant une base de chaque côté à chaque tour.",
            "Une méthode élégante : lis une base du début et transforme-la en marqueur (G pour C, T pour A), puis va enlever une base de la fin pour la re-marquer. À chaque passe tu rétrécis la partie C/A restante de 2 bases jusqu'à ce qu'il n'en reste plus aucune !"
        ),
        "cl_20_judiciary" to listOf(
            "Un brin XX a une longueur paire et sa première moitié est strictement identique à sa seconde moitié.",
            "Repère d'abord le milieu (en comptant deux par deux : retire une base d'un côté, déplace un marqueur de l'autre) et sépare les deux moitiés avec un marqueur G.",
            "Une fois les deux moitiés séparées par G, compare-les base par base (exactement comme dans Seraphim)."
        ),
        "cl_21_teachers" to listOf(
            "Vérifie d'abord la forme C*A*C* (et accepte le brin vide).",
            "Utilise des marqueurs G et T pour séparer les trois blocs ou les diminuer tous les trois ensemble.",
            "À chaque tour, retire une base du 1er bloc C, une base du bloc A du milieu, et une base du 3e bloc C en recopiant le reste. Accepte quand les trois blocs sont simultanément vides."
        ),
        "cl_22_politicians" to listOf(
            "Il s'agit d'annuler les bases par paquets de trois : deux C pour un A.",
            "À chaque tour, pose un marqueur G, lis la première base : si tu enlèves un A, tu dois supprimer deux C dans le même tour ; si tu enlèves un C, tu dois supprimer un second C puis un A.",
            "Si tu n'as plus rien à lire au début du tour (retour direct sur G), accepte. S'il manque une base à annuler avant de retomber sur G, rejette."
        ),
        "cl_23_academics" to listOf(
            "La file d'Hélicase est FIFO, mais tu peux simuler une pile en retirant la dernière base à chaque tour !",
            "Pour déplacer la dernière base vers une zone résultat, il faut un marqueur de séparation (G) entre la partie à traiter et la partie déjà inversée.",
            "Idée : encode temporairement chaque base par G (pour C) et T (pour A) à mesure que tu construis le résultat, ou utilise le principe « retirer la fin » (comme Robomecha) en boucle jusqu'à épuisement de la partie source."
        ),
        "cl_24_engineers" to listOf(
            "Un palindrome se vérifie en comparant la première base et la dernière base, puis en les supprimant toutes les deux.",
            "Les brins de longueur 0 ou 1 sont toujours des palindromes.",
            "À chaque tour, lis la 1re base et souviens-toi-en (deux branches : C et A). Pose un marqueur G, fais tourner tout le brin en gardant la dernière base en mémoire jusqu'à retrouver G, puis compare-la avec la 1re base retenue !"
        ),
        "cl_25_roborockets" to listOf(
            "Il faut échanger C↔A tout en préservant l'ordre initial.",
            "Pose un marqueur G à la fin du brin (il n'y a que des C et A en entrée).",
            "Boucle avec un capteur C/A : sur C écris A, sur A écris C. Quand la sortie droite (plus de C/A) arrive, lis et supprime le G avec un capteur G/T puis va à la sortie."
        ),
        "cl_26_roboplanes" to listOf(
            "Comme pour Roborockets, pose un marqueur G pour savoir quand tu as fait un tour complet.",
            "Sur un capteur C/A : si tu lis C, réécris C ; si tu lis A, ne réécris rien !",
            "Quand le capteur C/A n'a plus de C ni de A, enlève le marqueur G avec un capteur G/T et dirige vers la sortie."
        ),
        "cl_27_rocketplanes" to listOf(
            "Tu veux regrouper tous les C devant et tous les A derrière : l'ordre relatif entre bases identiques n'a pas d'importance.",
            "Utilise un compteur de A sous forme de marqueurs G (ou réécris d'abord tous les C puis tous les A en deux passes).",
            "En une passe avec marqueur T : lis le brin, réécris immédiatement chaque C, et pour chaque A écris un G à la place ! En deuxième passe, convertis tous les G en A à la fin du brin."
        ),
        "cl_28_robomecha" to listOf(
            "La file ne donne accès qu'à la tête : pour lire la dernière base, il faut mémoriser la base précédente à mesure que tu parcours le brin.",
            "Pose un marqueur G à la fin. Lis une base et retiens-la ; à chaque nouvelle base lue, réécris l'ancienne !",
            "Quand tu tombes enfin sur le marqueur G, la base que tu gardais en mémoire est la dernière du brin… mais il faut l'écrire en premier ! Fais alors une seconde passe pour la placer devant le reste."
        ),
        "cl_29_seraphim" to listOf(
            "Les deux brins X sont séparés par un marqueur G. Il suffit de comparer les deux moitiés base par base.",
            "Pour comparer la 1re base de la 1re moitié avec la 1re base de la 2e moitié, tu peux utiliser T comme marqueur mobile.",
            "À chaque tour, retire la 1re base avant G (et retiens C ou A), traverse le reste jusqu'à G (ou T), compare avec la 1re base de la seconde moitié, puis replace le marqueur G pour le tour suivant. Accepte quand les deux côtés sont vides."
        ),
        "cl_30_ophanim" to listOf(
            "Pour comparer deux nombres binaires X et Y, commence par ignorer les zéros (A) initiaux de chacun.",
            "Compare d'abord leurs longueurs (en retirant un bit à gauche de X et de Y ensemble) : le plus long est strictement plus grand !",
            "S'ils ont exactement la même longueur, compare-les bit par bit depuis le bit de poids fort (le premier différent décide immédiatement X > Y)."
        ),
        "cl_31_metatron" to listOf(
            "L'addition binaire est beaucoup plus simple en inversant X et Y afin d'avoir les bits de poids faible en tête.",
            "Tu peux additionner 1 à X et soustraire 1 à Y en boucle… mais c'est très lent : la bonne méthode consiste à traiter bit par bit avec une retenue (0 ou 1) !",
            "En maintenant deux états de retenue (retenue = 0 et retenue = 1), additionne le dernier bit de X, le dernier bit de Y et la retenue, écris le bit résultat dans la zone de sortie (codée avec T/G), puis avance jusqu'à vider X et Y."
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Rosalind ADN (9 niveaux)
        // ─────────────────────────────────────────────────────────────────────
        "rs_01_rna" to listOf(
            "Il s'agit d'une transcription : les bases C, A et G doivent garder exactement le même ordre, seul T devient G.",
            "Attention : tu ne peux pas simplement poser un marqueur G ou T à la fin, car l'entrée contient déjà des G et des T !",
            "Parcours la file en recopiant C, A, G et en convertissant T→G : pour repérer la fin de boucle, utilise un marqueur double ou une sentinelle rare (ex. un motif que tu distingues par un compteur d'état)."
        ),
        "rs_03_revc" to listOf(
            "Décompose le problème en deux étapes indépendantes : le complément (C↔G, A↔T) puis l'inversion complète.",
            "Tu peux inverser en premier (comme Academics) puis appliquer le complément, ou complémenter au fur et à mesure que tu construis le brin inversé.",
            "Une fois la dernière base extraite de l'entrée, écris directement sa base complémentaire (C→G, G→C, A→T, T→A) dans la zone résultat."
        ),
        "rs_04_purines" to listOf(
            "Tu dois rejeter tout C et tout T, et accepter tout brin qui ne contient que A et G.",
            "Utilise deux capteurs à la suite ? Attention : un capteur C/A consomme aussi une base G ou T s'il ne la reconnaît pas, sans la rejeter !",
            "Trie d'abord chaque base entre un capteur C/A et un capteur G/T : sur C/A, C rejette et A boucle ; si aucune C/A n'est en tête, passe à G/T où T rejette et G boucle, et seule la sortie droite de G/T accepte !"
        ),
        "rs_05_pyrim" to listOf(
            "C'est le problème exactement symétrique de Purines : seules C et T sont autorisées.",
            "Un seul capteur ne suffit pas, car C/A laisse passer G et T en sortie droite.",
            "Enchaîne un capteur C/A (A rejette, C boucle) et un capteur G/T (G rejette, T boucle) sur la même boucle, et relie la sortie droite (brin vide) vers la sortie."
        ),
        "rs_06_gc_even" to listOf(
            "Les bases A et T ne changent pas la parité du nombre de (G + C) : ignore-les.",
            "Garde deux états : « pair » et « impair ».",
            "Dans chaque état, lis une base : passe par un capteur C/A et un capteur G/T (en chaînant leurs sorties droites pour ne pas perdre de base). C ou G bascule d'état, A ou T reste dans le même état."
        ),
        "rs_07_atg" to listOf(
            "Tu cherches la sous-chaîne exacte A → T → G n'importe où dans le brin.",
            "Construis trois états : « début », « vient de lire A », « vient de lire AT ».",
            "Attention aux chevauchements : depuis « vient de lire AT », si tu lis A (au lieu de G), retourne dans « vient de lire A » et non au début ! Un G accepte immédiatement."
        ),
        "rs_08_cpg" to listOf(
            "Tu cherches le motif C immédiatement suivi de G.",
            "Deux états suffisent : « recherche » et « vient de lire C ».",
            "Depuis « vient de lire C », un G accepte immédiatement, un C reste dans l'état « vient de lire C », et A ou T retourne en « recherche »."
        ),
        "rs_09_splc" to listOf(
            "Il faut conserver uniquement C et A dans l'ordre initial, en supprimant tous les G et T.",
            "Un capteur C/A + un capteur G/T en boucle consomment toutes les bases : ne réécris que C et A.",
            "Pour détecter la fin de l'entrée, place d'abord un marqueur double ou gère l'arrêt dès que tu as retrouvé ton motif sentinelle."
        ),
        "rs_10_stop" to listOf(
            "Tu dois vérifier si les trois dernières bases forment exactement TAA ou TAG.",
            "Garde en mémoire la fin du brin lue jusqu'ici : « rien », « finit par T », « finit par TA », « valide (TAA ou TAG) ».",
            "Un T mène toujours vers « finit par T ». Après « T », un A mène vers « TA ». Après « TA », un A ou un G mène vers « valide » (qui accepte la fin de brin). Toute autre base te ramène à « rien »."
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Automates (10 niveaux)
        // ─────────────────────────────────────────────────────────────────────
        "au_01_mod3" to listOf(
            "En binaire (C=1, A=0), lire un nouveau bit b transforme la valeur n en 2n + b.",
            "Calcule simplement le reste modulo 3 ! Il n'y a que 3 états : r = 0, r = 1 et r = 2.",
            "Transitions (A=0, C=1) : depuis 0 → A:0, C:1 ; depuis 1 → A:2, C:0 ; depuis 2 → A:1, C:2. Seule la sortie droite de l'état 0 va vers la sortie."
        ),
        "au_02_no_aa" to listOf(
            "Seule la suite de deux A consécutifs est interdite.",
            "Deux états suffisent : « normal » et « vient de lire un A ».",
            "Depuis « vient de lire A », un C ramène à « normal » et un second A rejette. Les sorties droites des deux états mènent à la sortie."
        ),
        "au_03_even_c_odd_a" to listOf(
            "Combine deux compteurs de parité indépendants : C (pair/impair) et A (pair/impair).",
            "Il existe exactement 4 états possibles : (CC-pair, A-pair), (C-pair, A-impair), (C-impair, A-pair), (C-impair, A-impair).",
            "Chaque C bascule la parité des C, chaque A bascule la parité des A. Seul l'état (C-pair, A-impair) relie sa sortie droite à la sortie."
        ),
        "au_04_double_blocks" to listOf(
            "Le brin doit se découper entièrement en blocs CC et AA sans jamais laisser de base isolée.",
            "Trois états suffisent : « début de paire », « attend second C », « attend second A ».",
            "Depuis « début de paire » : fin de brin accepte, C va vers « attend C », A va vers « attend A ». Dans ces deux états, la bonne base ramène à « début de paire », tout le reste rejette."
        ),
        "au_05_mod5" to listOf(
            "Même principe que Modulo 3 : en binaire (C=1, A=0), un nouveau bit transforme le reste r en (2r + b) mod 5.",
            "Utilise 5 états (r = 0, 1, 2, 3, 4) disposés proprement en grille 11×11.",
            "Transitions (A=0, C=1) : 0→(0,1), 1→(2,3), 2→(4,0), 3→(1,2), 4→(3,4). Seul l'état 0 accepte la fin de brin."
        ),
        "au_06_third_last" to listOf(
            "Un automate déterministe doit se souvenir des 3 dernières bases lues (8 états possibles).",
            "Utilise deux colonnes ou un arbre de 3 niveaux : chaque état garde le triplet (b1, b2, b3) ; seule la valeur de b1 décide si l'on accepte à la fin.",
            "Quand une nouvelle base x arrive, passe de (b1, b2, b3) à (b2, b3, x). Accepte la fin de brin uniquement sur les 4 états commençant par C !"
        ),
        "au_07_more_c" to listOf(
            "C'est presque comme « Autant de C que de A », mais cette fois il doit rester au moins un C sans paire A.",
            "Pose un marqueur G pour un tour complet. À chaque tour, essaie d'éliminer une paire (un C et un A).",
            "Si tu lis un A mais que tu ne trouves aucun C à supprimer dans le tour, rejette. Si tu lis un C mais qu'il n'y a plus aucun A dans tout le reste du brin, accepte immédiatement !"
        ),
        "au_08_add_2" to listOf(
            "Ajouter 2 en binaire (C=1, A=0) revient à ajouter 1 à partir de l'avant-dernier bit (bit de poids 2), en laissant le dernier bit intact.",
            "Une fois le brin inversé, garde la toute première base (bit de poids 1) telle quelle et mets-la de côté, puis applique exactement la logique de +1 (Officers) sur tout le reste !",
            "Ré-inverse enfin le résultat pour retrouver l'ordre de lecture binaire normal."
        ),
        "au_09_duplicate" to listOf(
            "Ce niveau est très satisfaisant avec un marqueur de fin G.",
            "Place d'abord un marqueur G à la fin du brin (il n'y a que des C et A en entrée).",
            "Boucle avec un capteur C/A : sur C, écris deux fois C à la suite ; sur A, écris deux fois A. Dès que tu atteins la sortie droite, retire le G et sors !"
        ),
        "au_10_dyck" to listOf(
            "Une suite de parenthèses est équilibrée si chaque C (ouvrante) finit par être fermé par un A (fermante), sans jamais qu'un A précède son C.",
            "Il suffit d'éliminer les paires consécutives « CA » jusqu'à ce que le brin soit vide !",
            "À chaque tour avec un marqueur G, parcours le brin : dès que tu vois un C immédiatement suivi d'un A, supprime les deux. Si un tour entier ne supprime rien, accepte seulement s'il ne reste plus aucune base."
        ),

        // ─────────────────────────────────────────────────────────────────────
        // Pack Protéines (8 niveaux de synthèse protéique)
        // ─────────────────────────────────────────────────────────────────────
        "pr_01_dipeptide" to listOf(
            "Les briques d'acides aminés écrivent dans la chaîne protéique séparée, sans toucher au brin d'ADN !",
            "Il suffit d'un seul capteur C/A en boucle pour traduire tout le brin d'entrée.",
            "Branche C → +M → retour au capteur ; branche A → +K → retour au capteur ; sortie droite (fin du brin) → sortie."
        ),
        "pr_02_signal_met" to listOf(
            "La méthionine M est toujours le premier résidu émis, même si le brin d'ADN est vide.",
            "Place un bloc +M juste après l'entrée, puis boucle sur un couple capteur C/A + capteur G/T.",
            "Sur le capteur C/A, C et A rebouclent sans rien écrire ; sa sortie droite va vers G/T, où G → +L (boucle), T → +S (boucle), et la sortie droite (brin vide) mène à la sortie."
        ),
        "pr_03_codons_base" to listOf(
            "Chaque paire de bases forme un mini-codon qui produit exactement un acide aminé.",
            "Construis un arbre à 2 niveaux de capteurs C/A : le 1er lit la 1re base de la paire, le 2e lit la 2e base.",
            "Branche C → capteur C/A (C→+P, A→+S) ; branche A → capteur C/A (C→+L, A→+K). Les quatre sorties reviennent au 1er capteur, dont la sortie droite mène à la sortie."
        ),
        "pr_04_start_atg" to listOf(
            "La traduction ne démarre qu'après avoir rencontré le codon d'initiation ATG (sinon le brin est rejeté).",
            "Utilise 3 états de recherche pour détecter ATG (« rien », « vu A », « vu AT ») : attention, un nouveau A depuis « vu AT » ramène à « vu A » !",
            "Au G de ATG, émets +M puis entre dans la boucle de traduction finale : C→+P, T→+F, A et G bouclent en silence, et seule la sortie droite du vide accepte."
        ),
        "pr_05_ribosome" to listOf(
            "Le code est préfixe : chaque séquence commence de façon unique, sans jamais avoir à deviner la frontière du codon.",
            "Pars d'un couple (C/A puis G/T) au centre de la grille : C et G produisent directement +P et +L.",
            "Depuis la branche A, un second capteur lit A→+K ou T→(capteur G/T : G→+M). Depuis la branche T, un capteur G/T lit T→+F ou G→+W. Toutes les feuilles bouclent vers la racine !"
        ),
        "pr_06_stop" to listOf(
            "T est un codon Stop : il termine immédiatement la chaîne protéique en ajoutant W.",
            "Utilise un couple capteur C/A + capteur G/T en boucle pour traduire C→+P, A→+K et G→+L.",
            "Sur la branche T du capteur G/T, place +W puis connecte directement vers la sortie sans reboucler (les bases suivantes sont ignorées)."
        ),
        "pr_07_disulfide" to listOf(
            "Toute base autre que G est traduite immédiatement ; un G doit attendre de voir si la base suivante est un second G.",
            "Crée deux états : « normal » et « vient de lire G ».",
            "Depuis « vient de lire G » : un second G écrit +W (retour à « normal ») ; C, A, T ou la fin de brin écrivent d'abord +S-S puis +H (et traduisent la base lue ou sortent)."
        ),
        "pr_08_complexe" to listOf(
            "Découpe le circuit en deux étages : 1) détecter le codon d'initiation ATG puis écrire +M ; 2) traduire le corps du gène.",
            "Dans le corps du gène, garde 3 états : « normal », « vu G » (pour GG→S-S vs G→L) et « vu T » (pour TA→S+Stop vs T→F).",
            "Depuis « vu G », un T écrit +L puis saute vers « vu T » (ainsi GTA écrit L puis S et s'arrête). Depuis « vu T », un A écrit +S et file directement vers la sortie !"
        )
    )

    fun forLevel(levelId: String): List<String> =
        byLevelId[levelId]?.take(LevelDefinition.MAX_HINTS).orEmpty()

    fun attach(level: LevelDefinition): LevelDefinition =
        if (level.hints.isNotEmpty()) level else level.copy(hints = forLevel(level.id))
}
