# STAN — jeden aktywny krok

Aktualizacja: 2026-12-03 · ostatnio: Claude Code

## TERAZ (WIP=1)

- **Krok:** decyzja Wojtka o prywatności — repo `TeddyBadBoy/Claude` jest
  publiczne, a `CLAUDE.md` i `AGENTS.md` zawierają zdanie o ADHD i pamięci
  przy imieniu i nazwisku z `LICENSE`.
- **Status:** BLOCKED — czeka na decyzję Wojtka, nikt inny jej nie podejmuje.
- **Właściciel:** Wojtek
- **DONE GDY:** w tabeli Decyzje jest wpis z 2026-12-03 i zdanie o ADHD jest
  usunięte z publicznych plików albo repo jest prywatne.

## Następny krok (kolejka, nieaktywny)

1. Poprawić kafelek `STATUS POJAZDU / ZASILANIE AKU.` i pigułkę `5.0V` — pokazują
   napięcie baterii tabletu, nie akumulatora auta. Przemianować albo ukryć.
2. Przenieść szkielet aplikacji diagnostycznej z ChatGPT Sites (`index.html`,
   modale, formularze) do `app/`. Źródło: sesja „Work" w ChatGPT z 27.11.2026.

## Blokery

- **Prywatność:** publiczne repo + zdanie o ADHD w `CLAUDE.md` i `AGENTS.md`.
  Odblokowuje: decyzja Wojtka (prywatne repo / skrócony tekst instrukcji).
- **Mylące napięcie:** UI podaje napięcie tabletu jako „ZASILANIE AKU.".
  Odblokowuje: zmiana etykiety w `WeatherAndVehicleTiles.kt` i `TwinDialCockpitView.kt`.

## Decyzje

| Data | Decyzja | Powód |
| --- | --- | --- |
| 2026-11-28 | Miejsce wspólne = to repo na GitHubie, nie Poe ani Open WebUI | oba agenty mają tu narzędzia i pliki |
| 2026-11-28 | Folder w repo `claude`, nie nowe repo | sesja Claude Code ma dostęp tylko do `adhd-board` i `claude` |
| 2026-11-28 | Claude Code pisze, Codex sprawdza (na start) | wzorzec „jeden pisze, drugi sprawdza" |
| 2026-12-03 | Dodanie działającego Car Launchera „Amber Cockpit" w `bmw-x3-f25/launcher/` ze zrzutami UI | decyzja Wojtka („dodaj tam widoczny luncher"); bez kolizji z `app/` |

## Historia PASS/FAIL

| Data | Co | Wynik | Kto |
| --- | --- | --- | --- |
| 2026-11-28 | szkielet przestrzeni wspólnej | PRZYGOTOWANE | Claude Code |
| 2026-11-28 | pierwszy przegląd PR #2 (`bmw-x3-f25/`) | PASS | ChatGPT (GitHub connector) |
| 2026-12-03 | dodanie `bmw-x3-f25/launcher/` (Amber Cockpit + zrzuty UI) | PRZYGOTOWANE | Antigravity |
| 2026-12-03 | przegląd PR #2: uprawnienia, sekrety, sieć, prywatność, zgodność z brief.md | PASS z 2 × FAIL (prywatność, napięcie) | Claude Code |
