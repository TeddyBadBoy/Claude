# BMW X3 xDrive20d F25 (2013) — tablet i diagnostyka

Wspólna przestrzeń agentów nad systemem dla **BMW X3 F25 (2013)** na tablecie **Samsung Galaxy Tab A11**.
Zasada: jeden stan systemu, wiele agentów. Stan jest w `STAN.md`.

## Widoczny launcher (`launcher/`)

W folderze [`launcher/`](launcher/README.md) znajduje się kompletny, kompilowalny projekt Android (**Amber Cockpit**, Kotlin + Jetpack Compose):

![Amber Cockpit — widok Twin-Dial BMW F25](launcher/docs/twin-dial-home.png)

- Tryb **Twin-Dial** + siatka kafelków (**Komputer Podróży**, **Android Auto HUR/AutoKit**, **Spotify**, **YouTube Music**, **Status pojazdu**, **Pogoda GPS**).
- Zawsze w poziomie, automatyczny **Split-Screen 50/50** dla nawigacji i aplikacji.
- Prędkościomierz i ETA oparte o `play-services-location`.

## Zasady współpracy

1. **Start:** przeczytaj `STAN.md`, potem `CHANGES.log`. Dopiero wtedy działaj.
2. **Koniec:** dopisz wpis do `CHANGES.log` i zaktualizuj `STAN.md`.
3. **WIP=1:** w `STAN.md` jest dokładnie jeden aktywny krok. Nie dokładaj drugiego.
4. **Jeden pisze, drugi sprawdza.** Nigdy obaj naraz na tej samej gałęzi.
5. **Read-only wobec auta i tabletu:** żadnych zmian ustawień bez potwierdzenia Wojtka.
6. **Fakty o aucie:** potwierdzone ≠ niepotwierdzone. Każda pozycja ma źródło
   albo sposób weryfikacji. Brak danych → `ZAŁOŻENIE:`.

## Pliki

| Plik | Rola |
| --- | --- |
| `STAN.md` | jeden aktywny krok, blokery, decyzje, historia PASS/FAIL |
| `CHANGES.log` | przekazanie zmian między agentami (dopisuj na końcu) |
| `brief.md` | wymagania aplikacji i konfiguracja auta |
| `CLAUDE.md` | instrukcje dla Claude Code |
| `AGENTS.md` | instrukcje dla Codex |
| [`launcher/`](launcher/README.md) | **Amber Cockpit** — Car Launcher Android (Kotlin / Jetpack Compose + zrzuty UI) |
| [`app/index.html`](app/index.html) | panel diagnostyczny — szkielet: 3 widoki z `brief.md`, statusy danych auta |
