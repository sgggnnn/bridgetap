# Replay sharing

## Offline clipboard code

Open a replay's **Details → Copy share code**, or use **Tools → Copy share code**. Review what will be shared, then click **Copy share code**. Paste the complete `BTR1:` code into your message. The recipient opens **Import → Import from clipboard**, reviews the name, time, axis, technique, jumps and recording version, then clicks **Confirm import**. The recording is saved under **Imported** only after confirmation.

Codes contain a complete compressed `.btreplay` archive, a version prefix and a SHA-256 integrity checksum. They are limited to **1,900 characters**, leaving room inside a standard 2,000-character Discord message. Many full-world recordings exceed this limit. Use **Export shared file** instead; no frames, blocks or telemetry are dropped to make a code fit. A checksum detects corruption, not the sender's identity or trustworthiness.

By default, shared replays are complete: the recorded player name, UUID and skin, the replay name, server address, creation date and saved coordinate rows are included, so the web player shows your name and the same Flat/Tap Speed rows as in game. Only a fresh replay id is used, and local protection/import flags are not shared.

Turn on **Anonymize shared replays** in the share screen to remove the recorded player name, UUID, skin, custom replay name, server address, creation date and free-text notes. The shared name becomes **Shared replay** and techniques use canonical labels. Movement, coordinates, rotations, blocks, items, inputs, dimension and recorded sky/biome/weather context remain; coordinates/world geometry may still reveal the map. The choice is remembered (`anonymizeSharedReplays` in the BridgeTap config, OFF by default). Sharing never queries or adds the current player identity.

The old **Export replay file / Export file** action is unchanged and retains the original recording's identity and metadata. Use **Export shared file** with **Anonymize shared replays** on for an anonymized attachment. Importing or preparing a code never changes the source recording.

## Import safety

Both archive names are allowlisted and never used as output paths. Imported run identifiers must be UUIDs; collisions create a new UUID. Archives are limited to 10 MiB, their recording entries to 8 MiB, metadata to 1 MiB, and decompressed recording data to 16 MiB. Frame/block counts and every recording version are checked. Malformed or unsupported inputs produce an error instead of an import. Files are validated into an in-memory preview before confirmation, so changing the original file afterwards does not change the approved import.

Recording versions v4 (with or without placement provenance) and v5 keep their timing/version metadata. Existing sky-context formats remain supported; the existing reader discards legacy v6 recorded chat. No original files are rewritten. All code preparation and validation run on a background worker. The clipboard is read only when its button is pressed. This offline flow makes no network requests.

## Publier un lien web depuis le jeu

Dans les détails du replay, ouvre **Partager le replay**, puis clique sur
**Publier et copier le lien**. BridgeTap envoie l’archive de partage à
`bridgetap.com` et copie l’adresse de lecture. Envoie cette adresse à tes amis
pour qu’ils regardent le replay dans leur navigateur. Toute personne qui
possède le lien peut lire et télécharger le replay via le site.

La publication accepte les archives jusqu’à 4 Mio. Le nom, l’UUID et le skin
du joueur sont masqués par défaut. Les coordonnées et la géométrie enregistrées
restent visibles. L’export en fichier reste disponible depuis le même écran.

Pour activer la publication, déploie la racine du dépôt sur Vercel, lie le
domaine `bridgetap.com` et connecte une boutique Vercel Blob privée via
`BLOB_READ_WRITE_TOKEN`. L’aperçu local lit les fichiers sans stockage distant
(`npm --prefix web run dev`).
