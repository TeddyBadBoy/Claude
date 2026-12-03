# STAN — jeden aktywny krok

Aktualizacja: 2026-12-03 · ostatnio: Antigravity

## TERAZ (WIP=1)

- **Krok:** przegląd PR #2 z dodanym launcherem `bmw-x3-f25/launcher/` oraz
  ocena prywatności instrukcji przed scaleniem do `main`.
- **Status:** PRZYGOTOWANE
- **Właściciel:** Wojtek (push/przegląd prywatności) → Codex / Claude Code (review)
- **DONE GDY:** zmiany są na gałęzi `claude/new-session-kkpl7g` i drugi agent
  dopisał wynik przeglądu do `CHANGES.log`.

## Następny krok (kolejka, nieaktywny)

- Przenieść szkielet aplikacji diagnostycznej z ChatGPT Sites (`index.html`,
  modale, formularze) do `app/`. Źródło: sesja „Work" w ChatGPT z 27.11.2026.

## Blokery

- brak (po stronie repozytorium lokalnego; do wypchnięcia na GitHub potrzebna autoryzacja konta GitHub po stronie Wojtka)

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
