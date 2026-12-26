# Il Mister — app Android

Il gioco gira dentro una WebView: tutto quello che serve è in `app/src/main/assets/www`
(pagina del gioco, font e illustrazioni). Funziona offline e salva sul telefono la Carriera
e la partita in corso (se chiudi l'app, la ritrovi con **Riprendi la partita**).

## Novità della versione 0.6
- **Stili di squadra**: con 3 giocatori della stessa scuola in campo si accende il suo stile e il bonus vale per tutta la squadra (Tiki-taka, Contropiede, Gegenpressing, Catenaccio, Fantasisti).
- **12 combo con un nome**, come Cross e testa o Ruba e riparti: il nome appare in campo quando riescono, una stellina segna i compagni giusti e la scheda dice "Si trova bene con…". L'elenco è in Pausa → Stili e combo.
- **Mazzi ritoccati**: i tre della Partita veloce e quello iniziale delle Carriere nuove.
- Le Carriere e le partite iniziate con le versioni precedenti continuano.

## Novità della versione 0.5
- **200 carte**: 140 giocatori, 10 portieri e 50 azioni, con 64 abilità.
- **Nuova grafica**: figurine con un volto diverso per ogni giocatore, campo chiaro coi moduli ben visibili, Edicola con le bustine da strappare.
- **Nuovi comandi**: tocchi una carta o un giocatore e sul campo si accendono i bersagli coi numeri della sfida. Si può anche trascinare, tener premuto per la scheda e annullare.
- **Tiro e Parata** sono valori a parte, oltre a Tecnica e Marcatura.
- **Regole nuove**: dopo un gol la palla va a chi l'ha subito, intesa tra compagni di scuola, infortuni ed espulsioni, Piano partita, Zona Cesarini.
- **Carriera**: allenamento coi doppioni, stato di forma, mazzo da 25 a 30 carte (o "Ci pensa il Mister").
- **CPU** che sa giocare tutte le carte.
- **Italiano e inglese**: segue la lingua del telefono, si cambia dalla schermata iniziale.
- Le Carriere e le partite iniziate con le versioni precedenti continuano.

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
- Icona: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
