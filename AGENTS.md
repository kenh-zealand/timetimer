# Visuel Timer til Xiaomi Watch 2

## Opgave
Byg en selvstændig, offline timerapp til Xiaomi Watch 2 (Wear OS). Projektet skal kunne bygges på brugerens lokale Debian-computer, så vidt muligt fra terminalen uden krav om Android Studio. Lever komplet kildekode, en installerbar APK og en dansk vejledning til build, test og installation.

## Funktioner og brugerflade
- Brugerfladen skal være på dansk og tilpasset urets runde skærm, med tydelige, let trykbare betjeningsfelter.
- Timeren skal vise tiden visuelt som en rød skive, der aftager i takt med nedtællingen, inspireret af en Time Timer. Den resterende tid skal være let at aflæse.
- Brugeren skal kunne vælge en varighed fra 1 til 60 minutter og starte, pause og nulstille timeren.
- Uret skal vibrere, når tiden er gået. Undgå gentagne afslutningssignaler for samme nedtælling.
- Appen skal fungere offline og kunne bruges direkte på uret uden løbende forbindelse til telefonen.

## Teknisk kvalitet
- Nedtællingen skal være robust, når skærmen slukkes og appen går i baggrunden. Beregn resterende tid ud fra et vedvarende sluttidspunkt og et passende monotont ur frem for at tælle UI-ticks. Håndter pause, genoptagelse og nulstilling korrekt.
- Sørg for, at afslutning og vibration håndteres med en Wear OS-kompatibel baggrundsmekanisme; undersøg gældende begrænsninger, tilladelser og batteriadfærd for den valgte Android-version. Beskriv eventuelle begrænsninger ærligt og test på enheden, når muligt.
- Vælg Android- og Wear OS-versioner, afhængigheder og tilladelser, der er kompatible med Xiaomi Watch 2. Undgå unødvendige tilladelser og netværksafhængigheder. Gem relevant tilstand, så appen kan genskabe en aktiv eller pauset timer efter processtop; håndter genstart af uret eksplicit.
- Bevar eksisterende filer og brugerens ændringer. Undersøg projektet og de installerede værktøjer før ændringer. Installér eller konfigurér nødvendige værktøjer efter behov og inden for gældende tilladelser; forklar eventuelle hindringer.

## Leverance og kontrol
- Implementér hele appen med læsbar kildekode og et reproducerbart build. Generér en APK, der kan installeres på uret, og angiv dens præcise placering og om den er en debug- eller release-build.
- Test mindst valg af 1 og 60 minutter, start, pause/genoptag, reset, visuel nedtælling, afslutning og vibration samt baggrundsforløb med slukket skærm. Test også genskabelse af tilstand. Skeln tydeligt mellem automatiske tests, emulator og faktisk test på Xiaomi Watch 2; opfind ikke testresultater.
- Skriv en dansk README med forudsætninger, opsætning af Android SDK/JDK og terminalkommandoer til build og test, APK-sti samt fejlfinding. Angiv, hvad der faktisk er gennemført, og hvad der kræver fysisk ur eller brugerens medvirken.
- Medtag en praktisk dansk installationsvejledning: overfør APK til Android-telefonen, installér og brug Wear Installer 2, aktivér udviklerindstillinger og trådløs debugging på uret, forbind telefon og ur efter appens aktuelle anvisninger, og installér APK'en. Beskriv eventuel parring og IP-adresse/port, hvor det er relevant, og hvordan appen åbnes fra urets appmenu. Kontrollér aktuelle fremgangsmåder og angiv kilder, når muligt.
