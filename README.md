# Murmur

Application Android de notes vocales. On enregistre une note, un serveur l'envoie à Gemini, et l'application affiche un titre, une catégorie, un résumé, des points clés et la transcription.

## Ce que fait l'application

- Enregistrement audio avec chrono, pause et ondes en direct (3 minutes maximum)
- Analyse automatique de la note : titre, catégorie, résumé, points clés, transcription
- Liste des notes avec recherche et filtre par catégorie, favoris en premier
- Détail d'une note avec lecteur audio, partage, modification et suppression
- Transcription avec recherche surlignée et copie
- Rappel avec notification

## Technologies

- Android : Java, vues XML, Room, Volley, MediaRecorder, MediaPlayer
- Serveur : Python, FastAPI, API Gemini

## Lancer le serveur

1. Aller dans le dossier `server`.
2. Créer un fichier `.env` à partir de `.env.example` et y mettre la clé :

   ```
   GEMINI_API_KEY=votre_cle
   ```

3. Installer les dépendances et démarrer :

   ```
   python -m venv .venv
   .venv\Scripts\activate
   pip install -r requirements.txt
   uvicorn main:app --host 0.0.0.0 --port 8000
   ```

Le fichier `.env` n'est jamais versionné.

## Lancer l'application

Ouvrir le projet dans Android Studio et cliquer sur Run. Sur l'émulateur, l'application joint le serveur à l'adresse `http://10.0.2.2:8000`.

Avec un vrai téléphone, ajouter dans `local.properties` l'adresse de l'ordinateur sur le réseau local :

```
SERVER_URL=http://192.168.1.20:8000
```

Sans serveur, l'application fonctionne quand même : la note est enregistrée avec le message « Analyse indisponible » et un bouton « Réessayer ».
