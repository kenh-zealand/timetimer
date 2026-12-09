# TimeTimer til Wear OS

En selvstændig timer med dansk brugerflade. Vælg 1–60 minutter med − og + (hold en knap nede for hurtigt at ændre tiden i trin på fem minutter), tryk **Start**, og brug **Pause** eller **Nulstil**. Mens timeren kører, fylder skiven skærmen. Tryk på skiven for at vise knapperne; efter seks sekunder uden berøring vises skiven igen. Ved pause eller afslutning bliver knapperne synlige. Den røde skive viser den resterende andel af den valgte varighed og begynder helt rød; dens kant bevæger sig med uret mod nul, og tallene viser resterende minutter og sekunder. Ændring af minutvalg på en pauset timer starter et nyt valg. Det aktuelle klokkeslæt vises diskret øverst og følger urets valg af 12- eller 24-timersformat. Tryk på **Vib til/Vib fra** for at vælge, om uret skal vibrere, når tiden er gået. Indstillingen huskes, også når appen er i baggrunden. Appen behøver ikke telefon eller internet under brug.

## Versionering

Den aktuelle appversion er **1.4** (`versionCode` 5). Versionsnummeret og Androids stigende heltalskode vedligeholdes i `app/build.gradle`; den medfølgende APK skal bygges igen, når disse ændres. Se [CHANGELOG.md](CHANGELOG.md) for ændringer.

Ved nye versioner: Opdatér `versionName`, øg `versionCode`, flyt relevante punkter fra *Ikke udgivet* til en dateret version i ændringsloggen, og byg og kontrollér APK’en. Opdatér derefter den medfølgende APK i `releases/` og bekræft, at dens versionsoplysninger stemmer. `versionCode` skal altid øges for en ny Android-opdatering.

## Status for denne levering

Den senest opdaterede debug-APK er `releases/TimeTimer-debug.apk`, bygget med Gradle. Et nyt Gradle-build findes i `app/build/outputs/apk/debug/app-debug.apk`. Den ældre `TimeTimer-debug.apk` i projektroden er en tidligere udgave. Version 1.2 er tidligere installeret og åbnet i en Wear OS 4-emulator; langt tryk og vibrationskontakten blev afprøvet. Den relative skive i version 1.4 kræver fortsat test på ur eller emulator. Afslutning og faktisk vibration er ikke fuldt testet i emulatoren eller på Xiaomi Watch 2.

## Automatisk klargøring

På en Debian-computer med internetadgang kan du køre `./klargoer.sh` i projektmappen. Scriptet henter om nødvendigt JDK 21, Android SDK og Gradle lokalt i `.tools`, beder om accept af SDK-licenser, kører JVM-testen, bygger debug-APK’en og kontrollerer dens signatur. Det kræver `curl`, `unzip` og `tar`. Scriptet er syntakskontrolleret; et buildforsøg i det begrænsede agentmiljø blev stoppet af en socketbegrænsning.

## Forudsætninger og opsætning på Debian

JDK 17 eller 21, Android SDK Command-line Tools, Android SDK Platform 35, Build Tools 35.0.0 og Gradle 8.9 kræves. Bygget bruger Android Gradle Plugin 8.7.3 og henter afhængigheder første gang. Appen understøtter API 30+ og er målrettet API 35. Der kræves ikke Android Studio.

1. Installér for eksempel `sudo apt install openjdk-21-jdk unzip wget`.
2. Hent Linux-versionen af [Android SDK Command-line Tools](https://developer.android.com/studio#command-line-tools-only). Udpak den, så `sdkmanager` ligger i `~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager` (ZIP'ens mappe `cmdline-tools` skal omdøbes til `latest` og placeres i SDK'ets `cmdline-tools`-mappe).
3. Installér SDK-pakker og acceptér licenser:

```sh
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$PATH"
sdkmanager --licenses
sdkmanager 'platform-tools' 'platforms;android-35' 'build-tools;35.0.0'
```

4. Hent og udpak [Gradle 8.9 binary distribution](https://services.gradle.org/distributions/gradle-8.9-bin.zip), og tilføj dens `bin`-mappe til PATH. Kør i projektmappen:

```sh
gradle --version
gradle :app:assembleDebug
```

Den forventede sti til den automatisk signerede **debug-APK** er `app/build/outputs/apk/debug/app-debug.apk`. Filen findes efter et vellykket build. Projektet indeholder ingen Gradle-wrapper; Gradle-versionen skal derfor installeres separat. Første build kræver internet til Gradle-plugin og SDK; selve appen har ikke netværkstilladelse.

Kør den lille JVM-test af beregningerne med:

```sh
mkdir -p /tmp/visuel-timer-tests
javac -d /tmp/visuel-timer-tests app/src/main/java/dk/keha/visueltimer/TimerMath.java tests/TimerMathTest.java
java -cp /tmp/visuel-timer-tests TimerMathTest
```

Testen er bestået i dette miljø. Den tester minutgrænser, resterende tid, skivens andel og beregninger ved pause og genstart; den dækker ikke Android-komponenter eller enhedens vibration.

## Installation med telefon og Wear Installer 2

1. Download den medfølgende [TimeTimer-debug.apk](https://github.com/kenh-zealand/timetimer/raw/refs/heads/main/releases/TimeTimer-debug.apk) direkte til Android-telefonens Downloads. Den er en debug-APK; du behøver ikke bygge den først. Alternativt kan du overføre en APK fra computeren.
2. Installér [Wear Installer 2](https://play.google.com/store/apps/details?id=org.freepoc.wearinstaller2) på telefonen fra Google Play, og følg appens aktuelle vejledning. Ur og telefon skal være på samme Wi-Fi-netværk; sluk eventuelt for VPN eller netværksisolering.
3. På uret: Åbn **Indstillinger → Om → Versioner**, og tryk gentagne gange på **Buildnummer**, indtil udviklerindstillinger er aktive. Navne kan variere med Wear OS-versionen. Åbn **Udviklerindstillinger**, aktivér **ADB-fejlfinding** og **Trådløs fejlfinding**.
4. Åbn **Trådløs fejlfinding → Par ny enhed** på uret. Vælg parring i Wear Installer 2, og indtast parringskoden, et mellemrum og parringsporten som beskrevet i appens vejledning. Parringsporten er ofte forskellig fra den almindelige forbindelsesport. Godkend eventuelle tillidsdialoger på uret.
5. Angiv urets IP-adresse og den almindelige fejlfindingsport fra hovedsiden for trådløs fejlfinding i Wear Installer 2, hvis appen beder om det. Vælg **Custom APK**, og vælg TimeTimer-filen fra Downloads, og gennemfør installationen. Porte kan ændre sig, når fejlfinding slås til igen.
6. Åbn **TimeTimer** fra urets appmenu. Slå gerne trådløs fejlfinding fra efter installationen.

Uret skal først være sat op med en kompatibel Android-telefon. Xiaomi angiver Android 8 eller nyere, Google Play-tjenester og ingen understøttelse af Android Go eller telefoner uden Google Play. Se [Xiaomis specifikationer](https://www.mi.com/uk/product/xiaomi-watch-2/specs/).

### Alternativ: installation direkte fra Linux

Alternativt kan Android SDK's `adb pair IP:PARRINGSPORT` og derefter `adb connect IP:FORBINDELSESPORT` bruges fra computeren; installér den medfølgende APK med `adb -s IP:FORBINDELSESPORT install -r releases/TimeTimer-debug.apk`. Se [Googles vejledning til trådløs Wear OS-fejlfinding](https://developer.android.com/training/wearables/get-started/debug-wifi) og [udviklerens vejledning til Wear Installer 2](https://freepoc.org/wear-installer-2-help-page/). Menuer kan ændre sig; følg de aktuelle anvisninger i appen og på uret.

En APK bygget på en anden computer kan være signeret med en anden debugnøgle. Hvis opdatering af en tidligere installation afvises på grund af signaturen, skal den gamle installation afinstalleres først; det sletter dens gemte timertilstand.

## Teknisk virkemåde og begrænsninger

`SystemClock.elapsedRealtime()` måler tiden også når skærmen sover. En `AlarmManager`-alarm med `setExactAndAllowWhileIdle` vækker en broadcast receiver; den gemmer afslutningen før et cirka 10 sekunder langt vibrationsmønster i rytmen fra begyndelsen af An die Freude, så normal gentagen levering ikke giver flere signaler. Vibrationen gengiver rytmen, ikke melodienes tonehøjder. Alarmen kræver `USE_EXACT_ALARM` på Android 13+ og `SCHEDULE_EXACT_ALARM` på Android 12. Sidstnævnte kan påvirkes af systemets adgangsindstillinger. Appen skal være åbnet mindst én gang for at modtage genstartshændelsen.

Mens appen vises, anmoder den om at holde skærmen tændt. Efter 30 sekunder uden berøring dæmpes lysstyrken; ved berøring bruges urets normale lysstyrke igen. Det bruger mere batteri end almindelig dvale. Urets strømstyring eller systemindstillinger kan tilsidesætte skærmadfærden, og den skal afprøves på Xiaomi Watch 2. Se [Androids vejledning om skærmen på Wear OS](https://developer.android.com/training/wearables/always-on).

På den store nedtæller tænder et kort tryk lyset uden at åbne betjeningen. Hold fingeren på skærmen i ét sekund for at vise knapperne til blandt andet pause og tidsindstilling.
Tryk på den lille timerskive i betjeningen for at vende tilbage til fuld skærm.

Ved genstart nulstilles det monotone ur, så et gemt kalender-sluttidspunkt bruges til at beregne den resterende tid, hvorefter en ny alarm planlægges. Hvis tiden udløb, mens uret var slukket, forsøges vibration efter opstart og oplåsning. Ændring af urets klokkeslæt mellem start og genstart kan gøre denne genberegning upræcis. Hvis appen tvangsstoppes i systemindstillinger, kan Android annullere alarmer og stoppe broadcasts, indtil appen åbnes igen. Strømbesparelse, producenttilpasninger, genstart og systembegrænsninger kan forsinke eller forhindre signalet. Vibration kræver en fungerende vibrator og kan påvirkes af urets indstillinger. Et processtop er ikke det samme som tvangsstop: normal tilstand gemmes og genskabes.

Google beskriver [præcise alarmer og tilladelser](https://developer.android.com/develop/background-work/services/alarms) og [ændringer i Android 14](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms). `USE_EXACT_ALARM` er tiltænkt apps, hvor præcis alarm er en kernefunktion, og kan være underlagt Google Plays politik; dette projekt beskriver lokal installation, ikke Play-udgivelse.

## Test på ur

Følgende er **ikke udført** og skal prøves på Xiaomi Watch 2 efter build og installation:

- Vælg 1 og 60 minutter, kontrollér at grænserne fastholdes, og at skive og tekst er læselige på den runde skærm.
- Start, kontrollér aftagende skive, pause, vent, genoptag og nulstil. Bekræft at pause bevarer tiden, og at nulstilling gendanner den valgte varighed.
- Lad en etminutstimer udløbe med skærmen tændt og derefter med skærmen slukket og appen i baggrunden. Kontrollér én vibrationssekvens pr. nedtælling.
- Luk appens proces uden tvangsstop, åbn den igen under en aktiv og en pauset timer, og kontrollér tilstanden. Genstart uret både før og efter udløb og kontrollér genskabelse/signalet.
- Kontrollér adgang til præcise alarmer, samt opførsel med batterisparefunktion og urets forskellige vibrationsindstillinger.

Hvis build fejler, kontrollér `java -version`, `javac -version`, `gradle --version`, `ANDROID_HOME` og at SDK-licenserne er accepteret. Hvis installationen fejler, kontrollér Wi-Fi, at IP og de to porte er aktuelle, samt at uret har godkendt debugging. Hvis signalet mangler, kontrollér tilladelsen til præcise alarmer og vibration på uret, og gentag testen uden batterisparefunktion.
