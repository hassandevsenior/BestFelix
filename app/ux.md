# Best Félix — refonte graphique uniquement

L'application Best Félix existe déjà et fonctionne. Ta mission est de **changer son apparence, et rien d'autre** : couleurs, icônes, mascotte et icône de l'appli. Lis tout ce document avant de toucher au code.

## Règle n°1 : ne touche pas au fonctionnement

L'appli marche, et je ne veux aucune régression. Tu ne dois donc **pas** :
- réécrire, restructurer ou « améliorer » l'appli, même si tu vois des choses perfectibles ;
- modifier la logique métier : calculs d'XP, séries, jokers, pénalités de rechute, finances ;
- modifier la base de données : entités Room, DAO, migrations, repositories ;
- modifier la logique des ViewModels, la navigation, les routes ou les textes affichés ;
- ajouter, retirer ou renommer des fonctionnalités ;
- changer des dépendances, sauf si une étape ci-dessous l'exige explicitement.

Tu **peux** modifier :
- le thème : couleurs, `Theme.kt`, `Color.kt` et équivalents ;
- les paramètres visuels des composables : couleurs, formes, icônes, élévations, espacements ;
- les ressources : `res/drawable`, `res/mipmap-*`, `res/values/colors.xml`, `themes.xml` ;
- un nouveau package pour la mascotte, par exemple `ui/components/mascot/`.

Si un changement visuel demande une donnée qui n'est pas encore exposée à l'UI (par exemple le niveau ou l'état du jour pour la mascotte), **arrête-toi et demande-moi** avant de toucher à un ViewModel. Si tu as un doute sur ce qui est « graphique » ou « fonctionnel », demande aussi.

---

## Étape 0 : état des lieux (sans rien modifier)

Explore le projet et rends-moi un court rapport :
- où le thème est défini et comment les couleurs sont organisées ;
- la liste des **couleurs codées en dur** dans les composables (`Color(0x…)`, `Color.Red`, etc.), avec les fichiers concernés ;
- les icônes utilisées et leur source (Material Icons, drawables, autres) ;
- l'icône de lancement actuelle ;
- la liste des fichiers que tu prévois de modifier ou de créer.

Puis **attends ma validation** avant de commencer.

---

## Charte graphique

Ambiance : **apaisante et naturelle**. Un vert pelouse doux sur un fond lavande très pâle, de l'or pour la récompense, du rouge pour la douleur.

### Thème clair

| Rôle | Couleur | Usage |
|---|---|---|
| Vert pelouse | `#4C9A5B` | Couleur principale : boutons, onglet actif, barres de progression des projets et de l'épargne |
| Vert texte | `#2F7A41` | Texte ou icône verte sur fond clair (meilleur contraste) |
| Vert conteneur | `#D6ECD9` | Fonds de puces et badges verts |
| Fond lavande | `#F3F0FA` | Fond de l'appli. Doit rester **très pâle** |
| Surface | `#FFFFFF` | Cartes, bottom sheets, barre de navigation |
| Lavande moyenne | `#E8E3F4` | Pistes des barres de progression, puces inactives, champs de saisie |
| Bordures | `#D3CCE6` | Séparateurs, contours |
| Texte principal | `#1F1B2E` | |
| Texte secondaire | `#625B77` | Métadonnées, légendes |
| Or vif | `#F5B82E` | **Remplissages uniquement** : barre d'XP, bouton validé, badges gagnés, pastilles de série |
| Or texte | `#8A5F00` | Chiffres et textes liés aux XP sur fond clair (l'or vif y est illisible) |
| Or conteneur | `#FDF0CC` | Fond du badge de niveau, des toasts « +XP » |
| Rouge vif | `#E5484D` | Remplissages : bouton « J'ai rechuté », courbe en dette, pastilles « En retard » |
| Rouge texte | `#C2333A` | Texte rouge sur fond clair (dette, montant dû) |
| Rouge conteneur | `#FCE4E4` | Fond de l'avertissement de rechute |

### Thème sombre (« lavande nuit »)

| Rôle | Couleur |
|---|---|
| Fond | `#17141F` |
| Surface | `#211D2C` |
| Lavande moyenne | `#2C2739` |
| Bordures | `#3B3550` |
| Texte principal | `#ECE8F5` |
| Texte secondaire | `#A9A2BF` |
| Vert pelouse | `#6CC07C` (texte sur vert : `#0E2414`) |
| Vert conteneur | `#24402B` |
| Or vif | `#F5B82E` (lisible en texte comme en remplissage sur fond sombre) |
| Or conteneur | `#3A2F12` |
| Rouge vif | `#FF6B6E` |
| Rouge conteneur | `#3D1E21` |

### Règles d'usage

- **Sens des couleurs** : le vert sert à la structure et à la progression, l'or **uniquement** à la récompense (XP, séries, validations, niveau), le rouge **uniquement** à la douleur (rechutes, dettes, retards). Ne les mélange pas.
- Le vert étant la couleur principale, il ne sert plus à signaler un « succès ». Un crédit soldé ou un solde positif s'affiche en vert texte, sans couleur supplémentaire.
- Branche la palette sur un `ColorScheme` Material 3 complet (clair et sombre). Désactive le dynamic color pour garder l'identité. Ajoute les couleurs sans équivalent Material (or, or texte, rouge texte, conteneurs) dans une classe d'extension fournie par `CompositionLocal`, par exemple `BestFelixColors`.
- **Plus aucune couleur codée en dur** dans les composables : tout passe par le thème.
- Vérifie que chaque texte a un contraste d'au moins 4,5:1 avec son fond, dans les deux thèmes. Si une combinaison échoue, dis-le-moi plutôt que de changer la charte en silence.
- Le thème suit le réglage du téléphone (clair ou sombre).

---

## Icônes de l'interface

- Une seule famille : **Material Symbols, style Rounded**, graisse 400.
- Icône **vide** (fill 0) par défaut, **pleine** (fill 1) pour l'onglet sélectionné.
- Importe-les en vector drawables (Android Studio > New > Vector Asset, ou fichiers SVG de fonts.google.com/icons convertis en XML). Si le projet utilise déjà `Icons.Rounded` de `material-icons-extended` partout de façon cohérente, signale-le-moi à l'étape 0 et on décidera ensemble.
- Remplace toute icône d'une autre famille ou dessinée à la main.
- Correspondances suggérées pour la barre du bas :
    - Aujourd'hui : `wb_sunny`
    - Habitudes : `task_alt`
    - Projets : `flag`
    - Finances : `account_balance_wallet`
    - Notes : `sticky_note_2`
- Bouton d'aide sur les règles : `info`. Rechute : `heart_broken`.
- Couleurs : texte secondaire pour les icônes inactives, vert pelouse pour l'onglet actif.

---

## Mascotte : la Pousse

Une petite plante qui illustre le système récompense / douleur : elle grandit quand je progresse et fane quand je rechute.

### Dessin

- Dessinée **entièrement en code** : un composable `Mascot` qui dessine avec `Canvas` (ou `ImageVector`), sans image matricielle.
- Style simple et géométrique, formes arrondies, aplats de couleur sans dégradé complexe. Elle doit rester lisible à 48 dp comme à 160 dp.
- Éléments : une petite butte de terre (lavande foncée `#8E84AD`, ou `#4A4361` en thème sombre), une tige et des feuilles vert pelouse, un visage minimal (deux points pour les yeux, une petite bouche) sur la feuille principale ou la tige.
- Couleurs tirées uniquement de la charte.

### Signature

```kotlin
@Composable
fun Mascot(stage: MascotStage, mood: MascotMood, modifier: Modifier = Modifier)
```

### Croissance (`MascotStage`), selon le niveau du système de récompense

| Niveau | Stade | Apparence |
|---|---|---|
| 1–2 | Graine | Une graine qui pointe hors de la terre, un mini-germe |
| 3–4 | Pousse | Une tige courte, deux feuilles |
| 5–7 | Plante | Tige plus haute, quatre feuilles |
| 8–11 | Arbuste | Plusieurs tiges, feuillage plus dense |
| 12+ | Arbre | Petit arbre au tronc fin avec une couronne de feuilles |

### Humeur (`MascotMood`)

| Humeur | Quand | Apparence |
|---|---|---|
| Neutre | Par défaut | Feuilles droites, visage calme |
| Contente | Au moins une habitude validée aujourd'hui | Sourire, léger balancement |
| Rayonnante | Journée parfaite ou passage de niveau | Halo or vif `#F5B82E` doux autour, sourire, petites étincelles or |
| Fanée | Rechute aujourd'hui, ou solde d'une habitude à abandonner en dette | Tige courbée, feuilles tombantes et désaturées, yeux tristes |

Calcule le stade et l'humeur dans une **fonction pure** de l'UI à partir des données que l'écran reçoit déjà (niveau, habitudes validées du jour, rechutes du jour, soldes). Si une de ces données n'arrive pas jusqu'à l'écran, demande-moi avant de modifier un ViewModel.

### Animations

- Balancement lent et léger au repos (cycle de 3 à 4 secondes).
- Transition animée entre deux humeurs (tige qui se redresse, couleur des feuilles qui revient).
- Petit rebond quand je valide une habitude.
- Si les animations sont désactivées sur le téléphone, la mascotte reste statique.

### Où l'afficher

- En-tête de l'écran **Aujourd'hui**, à côté du « Salut Félix » (taille 72 à 96 dp).
- **États vides** des listes (taille moyenne), pour remplacer les écrans vides.
- **Bottom sheet de rechute** : la Pousse fanée, au-dessus de l'avertissement.
- **Passage de niveau** : la Pousse rayonnante, avec le nouveau stade si elle grandit.

Crée aussi un écran de prévisualisation (`@Preview`) qui montre les 5 stades × 4 humeurs dans les deux thèmes, pour que je valide le dessin d'un coup d'œil.

---

## Icône de l'appli

- **Adaptive icon** Android (`mipmap-anydpi-v26/ic_launcher.xml` et `ic_launcher_round.xml`), en vector drawables.
- **Arrière-plan** : fond lavande `#F3F0FA` uni.
- **Premier plan** : la Pousse au stade « Pousse » (tige et deux feuilles vert pelouse `#4C9A5B`), sans visage pour rester lisible en petit, avec une petite touche or `#F5B82E` (une graine ou un point lumineux). Tout doit tenir dans la **zone de sécurité de 66 dp** au centre du canevas de 108 dp.
- **Calque monochrome** pour les icônes thématiques d'Android 13 et plus : la même silhouette, en une seule couleur.
- Supprime les anciennes icônes par défaut devenues inutiles.
- Mets aussi l'écran de démarrage (splash screen) aux couleurs de l'appli : fond lavande, icône de la Pousse.

---

## Ordre de travail

Avant de commencer, rappelle-moi de faire un commit ou de créer une branche Git, pour pouvoir revenir en arrière.

0. État des lieux, puis validation (voir plus haut).
1. Thème : palette claire et sombre, `ColorScheme`, couleurs d'extension.
2. Remplacement de toutes les couleurs codées en dur par celles du thème.
3. Icônes Material Symbols Rounded.
4. Mascotte : le composable et l'écran de prévisualisation. **Montre-moi la preview et attends ma validation** avant de l'intégrer aux écrans.
5. Intégration de la mascotte dans les écrans.
6. Icône de l'appli et splash screen.
7. Vérification finale : passe sur chaque écran en thème clair et sombre, et liste ce que je dois regarder sur mon téléphone.

Après chaque étape :
- vérifie que le projet **compile** et que les **tests unitaires existants passent toujours** ;
- résume en 3 lignes ce qui a changé et ce que je dois vérifier visuellement.

Si une étape t'oblige à toucher à autre chose que l'apparence, arrête-toi et explique-moi pourquoi.