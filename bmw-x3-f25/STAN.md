# STAN — jeden aktywny krok

Aktualizacja: 2026-12-04 (wieczór) · ostatnio: Claude Code

## TERAZ (WIP=1)

- **Krok:** zbudować launcher (`./gradlew assembleDebug`) i sprawdzić na Tab A11,
  że kafelek mówi STATUS TABLETU, a nie STATUS POJAZDU.
- **Status:** PRZYGOTOWANE — etykiety zmienione w repo, kompilacji nie uruchomiono
  (ta sesja nie ma Android SDK).
- **Właściciel:** Wojtek albo Antigravity
- **DONE GDY:** na tablecie widać BATERIA TABLETU / NAPIĘCIE TABLETU i ikonę
  baterii zamiast samochodu. Wynik PASS/FAIL w Historii.

## Następny krok (kolejka, nieaktywny)

1. Komputer podróży w launcherze: ujednolicić czas i prędkość (diagnoza w `CHANGES.log`).
2. Wybór aplikacji diagnostycznej i adaptera OBD → uzupełnić `brief.md` i `app/`.

## Blokery

- **Brak źródła danych z auta:** nie wybrano aplikacji diagnostycznej ani adaptera.
  Odblokowuje: decyzja Wojtka.

## Decyzje

| Data | Decyzja | Powód |
| --- | --- | --- |
| 2026-11-28 | Miejsce wspólne = to repo na GitHubie, nie Poe ani Open WebUI | oba agenty mają tu narzędzia i pliki |
| 2026-11-28 | Folder w repo `claude`, nie nowe repo | sesja Claude Code ma dostęp tylko do `adhd-board` i `claude` |
| 2026-11-28 | Claude Code pisze, Codex sprawdza (na start) | wzorzec „jeden pisze, drugi sprawdza" |
| 2026-12-03 | Dodanie działającego Car Launchera „Amber Cockpit" w `bmw-x3-f25/launcher/` ze zrzutami UI | decyzja Wojtka („dodaj tam widoczny luncher"); bez kolizji z `app/` |
| 2026-12-04 | Dane tabletu nazywać tabletem, nie pojazdem (PRZEMIANUJ, nie ukrywać) | decyzja Wojtka; kierowca nie może brać 5,0 V tabletu za akumulator auta |
| 2026-12-03 | Usunąć zdanie osobiste z `CLAUDE.md` i `AGENTS.md`; repo zostaje publiczne | decyzja Wojtka; repo publiczne |
| 2026-12-03 | `app/` startuje od minimalnego szkieletu (bez przenoszenia z ChatGPT Sites) — zmienia zdanie „nie budować od zera" z `brief.md` | decyzja Wojtka; kodu z Sites nie ma w repo |
| 2026-12-03 | W publicznym repo bez VIN i numeru rejestracyjnego | dane identyfikujące auto |

## Historia PASS/FAIL

| Data | Co | Wynik | Kto |
| --- | --- | --- | --- |
| 2026-11-28 | szkielet przestrzeni wspólnej | PRZYGOTOWANE | Claude Code |
| 2026-11-28 | pierwszy przegląd PR #2 (`bmw-x3-f25/`) | PASS | ChatGPT (GitHub connector) |
| 2026-12-03 | dodanie `bmw-x3-f25/launcher/` (Amber Cockpit + zrzuty UI) | PRZYGOTOWANE | Antigravity |
| 2026-12-03 | przegląd PR #2: uprawnienia, sekrety, sieć, prywatność, zgodność z brief.md | PASS z 2 × FAIL (prywatność, napięcie) | Claude Code |
| 2026-12-04 | test `app/index.html` w emulowanym Tab A11 (893×533 CSS, dotyk) | PASS — 3 widoki, bez poziomego przewijania, zapamiętywanie działa, 0 błędów | Claude Code |
| 2026-12-04 | przemianowanie 4 mylących etykiet tabletu w launcherze | PRZYGOTOWANE — bez kompilacji | Claude Code |
| 2026-12-03 | szkielet `app/index.html` (3 widoki, test Playwright 1340×800, 0 błędów konsoli) | PRZYGOTOWANE | Claude Code |
