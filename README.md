# ChromaScreen

Application Android de teinte personnalisable par surcouche d'écran (`TYPE_APPLICATION_OVERLAY`), sans root.

## Fonctionnalités
- Teinte réglable de 0 à 359°
- Intensité de teinte réglable de 0 à 100 %
- Préréglages jaune, ambre, orange et rouge
- Assombrissement supplémentaire réglable de 0 à 60 %
- Activation et désactivation du filtre
- Accès aux réglages d'affichage Android/ColorOS pour compléter le filtre

## Limites importantes
ChromaScreen utilise une surcouche semi-transparente : ce n'est pas une transformation colorimétrique native de chaque pixel comme un filtre système iOS. Les contenus protégés, certaines fenêtres système et certaines interfaces peuvent ignorer ou masquer la surcouche. Android réserve les API de transformation globale de l'affichage aux composants système privilégiés. Le contraste et la saturation globaux ne sont donc pas modifiés par cette application.

Pour réduire davantage la lumière bleue, active également le réglage natif Confort des yeux de ColorOS.

## Compilation
`gradle assembleDebug`

L'APK est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Installation
Installer l'APK, ouvrir l'application, autoriser « Afficher par-dessus les autres applications », puis activer le filtre.

## Version cible
compileSdk 36 / targetSdk 35 / minSdk 26. À tester sur l'appareil réel avant diffusion.
