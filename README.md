# Il Mister — app Android

Il gioco gira dentro una WebView: tutto quello che serve è in `app/src/main/assets/www`
(pagina del gioco, font e illustrazioni). Funziona offline e salva sul telefono la Carriera
e la partita in corso (se chiudi l'app, la ritrovi con **Riprendi la partita**).

## Novità della versione 0.2
- Schermata di partita pensata per il telefono: sta tutta in uno schermo, anche sui modelli piccoli.
- Tabellone in alto, campo con il pallone che si sposta, cronaca in una riga (toccala per la cronaca completa).
- I giocatori che possono agire brillano di verde; le carte che non puoi pagare sono grigie.
- Menu di pausa (☰): regole, cronaca, suoni, abbandona partita.
- Tasto Indietro di Android: chiude i pannelli, mette in pausa, torna al menu.
- Suoni (fischietto, tiro, gol) e vibrazione, disattivabili dall'icona dell'altoparlante.
- Le carte senza disegno hanno un'immagine provvisoria (maglia con numero per i giocatori,
  icona per le azioni) al posto del riquadro grigio.
- Compatibile con Android 15/16 (target SDK 36, schermo intero con barre di sistema gestite).

## Aggiungere un'illustrazione
1. Formato 3:4 (consigliato 480×640, WebP). Il nome del file è l'id della carta: per esempio
   `img/bandiera.webp` per Franco Bandiera. Gli id sono le chiavi dell'oggetto `D` in `index.html`.
2. In `index.html` aggiungi l'id all'elenco `const IMG=new Set([...])`.

Conversione rapida da terminale:
```bash
magick originale.png -resize 480x640^ -gravity north -extent 480x640 -quality 82 app/src/main/assets/www/img/ID.webp
```

## Giocare dal browser (anche su iPhone)
Il gioco è una pagina web: su GitHub viene pubblicato da solo con GitHub Pages
(workflow `.github/workflows/pages.yml`) a ogni modifica della cartella `app/src/main/assets/www`.
Basta aprire il link `https://<utente>.github.io/<repository>/` nel browser del telefono.

Su iPhone: apri il link in **Safari**, tocca **Condividi → Aggiungi alla schermata Home**.
Il Mister comparirà con la sua icona e si aprirà a schermo intero, come un'app.
Carriera e partita in corso restano salvate sul telefono di ciascuno.

La prima volta va attivato GitHub Pages: nel repository, **Settings → Pages → Source: GitHub Actions**.

## Tre modi per ottenere l'APK

### 1. Android Studio (il più semplice)
1. Apri Android Studio → **Open** → scegli questa cartella.
2. Aspetta che finisca la sincronizzazione di Gradle (la prima volta scarica un po' di roba).
3. Menu **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
4. L'APK è in `app/build/outputs/apk/debug/app-debug.apk`: copialo sul telefono e installalo
   (serve abilitare "Installa app sconosciute").

### 2. Da terminale (serve l'Android SDK e un JDK 17 o più recente)
```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties   # metti il percorso del tuo SDK
./gradlew assembleDebug
```

### 3. Senza installare niente: GitHub
1. Crea un repository su GitHub e caricaci questa cartella.
2. Il workflow in `.github/workflows/build-apk.yml` parte da solo a ogni push
   (oppure dalla scheda **Actions → Compila APK → Run workflow**).
3. A fine build scarichi l'APK dalla sezione **Artifacts** del workflow.

## Aggiornare il gioco
Modifica i file in `app/src/main/assets/www`, alza `versionCode` in `app/build.gradle` e ricompila.
Per provare la pagina sul computer: `python3 -m http.server --directory app/src/main/assets/www`
e apri `http://localhost:8000` con la finestra in formato telefono.
Per pubblicarlo sul Play Store serve una build **release** firmata (Build → Generate Signed Bundle).

## Dati tecnici
- Package: `it.ilmister.carte` · minSdk 26 (Android 8) · targetSdk 36 (Android 16)
- Android Gradle Plugin 8.13.1 · Gradle 8.13
- Nome dell'app: `app/src/main/res/values/strings.xml`
- Icona: `app/src/main/res/drawable/ic_launcher_foreground.xml` (vettoriale)
