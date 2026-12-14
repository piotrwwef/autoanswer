BUDOWANIE (potrzebny Java 21):
  Brak gradlew w paczce. Dwie opcje:
  A) Zainstaluj Gradle 9.2+ (gradle.org/install) i w tym folderze wpisz:  gradle build
  B) Pobierz szablon z fabricmc.net/develop (1.21.11), skopiuj z niego pliki gradlew, gradlew.bat
     i folder gradle/ tutaj, potem:  gradlew.bat build
Gotowy plik: build\libs\autoanswer-1.0.0.jar -> wrzuc do .minecraft\mods (obok Fabric API)
Komenda w grze: /autoanswer  (wlacz/wylacz)
Opoznienie odpowiedzi: AutoAnswerMod.java -> MIN_DELAY_MS / MAX_DELAY_MS
Jesli build krzyczy o wersje Fabric API, zmien fabric_api_version w gradle.properties
(lista: modrinth.com/mod/fabric-api/versions, filtr 1.21.11).

BEZ INSTALOWANIA NICZEGO (GitHub Actions):
  1. Konto na github.com -> New repository (np. autoanswer) -> Create
  2. "uploading an existing file" -> przeciagnij ZAWARTOSC folderu autoanswer (razem z folderem .github) -> Commit
  3. Zakladka Actions -> poczekaj na zielony ptaszek -> kliknij przebieg -> na dole Artifacts: autoanswer-jar
  4. Pobierz, rozpakuj zip -> w srodku jest .jar (ten plik wrzucasz do Modrinth / mods)
