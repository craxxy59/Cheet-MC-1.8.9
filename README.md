# CheetMC — Client Minecraft 1.8.9

Client modulaire pour **Minecraft 1.8.9** (Forge). Utilisez-le uniquement là où les mods / cheats sont autorisés (solo, serveur privé, etc.).

## Prérequis

- **JDK 8** (Java 8) — obligatoire pour Forge 1.8.9
- Connexion internet pour le premier build (téléchargement de Minecraft / Forge)

## Compilation

```powershell
cd "l:\Hugo\Documents\programmation\Cheet MC 1.8.9"
.\gradlew setupDecompWorkspace
.\gradlew build
```

### `setupDecompWorkspace` bloqué à `:deobfMcSRG` ?

C’est **normal**. Cette étape désobfusque tout Minecraft avec SpecialSource : peu de logs, souvent **15 à 45 minutes** la première fois.

1. **Ne pas interrompre** (ne pas répondre `O` à « Terminer le programme »).
2. Ouvrir le **Gestionnaire des tâches** : `java.exe` doit utiliser du **CPU** (souvent 25–100 %). Si le CPU tourne, ça avance.
3. Exclure le dossier du projet et `%USERPROFILE%\.gradle` de **Windows Defender** (ralentit énormément).
4. Utiliser **JDK 8 uniquement** (pas Java 11/17/21).
5. Pour voir plus de logs :
   ```powershell
   .\gradlew setupDecompWorkspace --info
   ```
6. Si vraiment planté (0 % CPU pendant **>15 min**) :
   ```powershell
   .\gradlew --stop
   rmdir /s /q .gradle
   .\gradlew setupDecompWorkspace --no-daemon
   ```

Quand c’est fini, tu verras `BUILD SUCCESSFUL` puis tu peux lancer `.\gradlew build` ou `.\gradlew runClient`.

Le JAR pour **Prism / Forge installé** se trouve dans `build/libs/CheetMC-1.0.0.jar` (sans `-dev`).

> **Important :** n’utilisez **pas** `CheetMC-1.0.0-dev.jar` dans Prism — c’est la version développement (noms MCP) et le jeu crashera avec `NoSuchMethodError: getMinecraft`.

## Prism Launcher

1. Instance **Minecraft 1.8.9** + **Forge 11.15.1.2318**.
2. Onglet **Mods** → ajoutez `CheetMC-1.0.0.jar` (recompilé après `.\gradlew build`).
3. Java **8** (JDK/JRE 8, pas Java 17+).

## Lancement en dev

```powershell
.\gradlew runClient
```

## Installation

1. Installez [Forge 1.8.9](https://files.minecraftforge.net/maven/net/minecraftforge/forge/index_1.8.9.html) (version **11.15.1.2318**).
2. Copiez `build/libs/CheetMC-1.0.0.jar` (pas le `-dev`) dans le dossier `mods` de votre profil Minecraft 1.8.9.

## Contrôles

| Touche | Action |
|--------|--------|
| **Right Shift** | Ouvrir / fermer le ClickGUI |
| **R** | KillAura |
| **F** | Fly |
| **V** | Speed |
| **B** | Fullbright |
| **Z** | Sprint (toggle) |

Les modules sans touche par défaut s’activent depuis le ClickGUI.

## Modules inclus

| Catégorie | Modules |
|-----------|---------|
| Combat | KillAura, AutoClicker, Velocity, Criticals, AimAssist, Reach |
| Mouvement | Sprint, Fly, Speed, NoFall, Step, Jesus, Spider, SafeWalk, Timer |
| Joueur | FastPlace, NoSlow, FastBreak, FastEat, AutoTool, AutoArmor |
| Render | Fullbright, ESP, Tracers, ChestESP, NoHurtCam, Freecam, HUD, Nametags (stub) |
| Divers | AutoRespawn, AntiAFK, FastUse |

## Structure du projet

```
src/main/java/com/cheetmc/
├── CheetMC.java          # Point d'entrée Forge
├── client/               # Singleton client
├── handler/              # Événements Forge (tick, render, clavier)
├── module/               # Base Module + ModuleManager
├── module/impl/          # Implémentations par catégorie
├── ui/                   # ClickGUI
└── util/                 # Timer, rendu, entités
```

## Étendre

1. Créez une classe qui étend `Module`.
2. Enregistrez-la dans `ModuleManager.registerDefaults()`.
3. Implémentez `onTick()` et/ou `onRender3D()`.

## Avertissement

L’utilisation de cheats sur des serveurs publics peut entraîner un **bannissement**. Ce projet est fourni à des fins éducatives.

**Ce client n’est pas « indétectable ».** C’est un mod Forge client-side : les serveurs avec anticheat (Hypixel, etc.) analysent les paquets, la vitesse, les angles, etc. Les modules type Fly, Timer, Speed ou KillAura restent détectables. Utilise CheetMC en **solo** ou sur un **serveur privé** où c’est autorisé.
