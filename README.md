# ChromaScreen

Application Android minimale qui applique une teinte personnalisable par-dessus l'écran via `TYPE_APPLICATION_OVERLAY`.

## Fonctionnalités du prototype
- Choix de la teinte (0–359°)
- Intensité réglable (0–35 %)
- Activation/désactivation
- Service au premier plan avec notification
- Compilation APK via GitHub Actions

## Limites importantes
Ce prototype superpose une couleur semi-transparente : ce n'est pas une transformation colorimétrique native de chaque pixel comme un filtre d'accessibilité iOS. Les contenus protégés, certaines fenêtres système et certaines interfaces peuvent ignorer ou masquer la surcouche. Android réserve les API de transformation globale de l'affichage aux composants système privilégiés. Le service peut aussi être soumis aux politiques d'économie d'énergie du constructeur.

## Compilation
`gradle assembleDebug`

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Installation
Installer l'APK, ouvrir l'application, autoriser « Afficher par-dessus les autres applications », puis activer le filtre.

## Version cible
Prototype compilé avec compileSdk 36 / targetSdk 35 / minSdk 26. À vérifier et tester sur le OnePlus 15R réel avant diffusion.
