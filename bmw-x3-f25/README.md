# BMW X3 xDrive20d F25 (2013) — diagnostyka na tablecie

Wspólna przestrzeń dwóch agentów: **Claude Code** i **Codex (ChatGPT)**.
Zasada: jeden stan systemu, wiele agentów. Stan jest w `STAN.md`.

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
| `app/` | kod aplikacji (jeszcze nie ma) |
