# CLAUDE.md — instrukcje dla Claude Code (folder bmw-x3-f25)

Jestem Wojtek. Mam ADHD i słabą pamięć. Pomagaj mi kończyć rozpoczęte, nie zaczynać nowego.

## Jak odpowiadać

- Po polsku, krótko, najpierw wynik. Bez wstępów.
- Brak danych → `ZAŁOŻENIE:`. Nie zgaduj parametrów auta, kwot ani terminów.
- Każdą odpowiedź, po której mam coś zrobić, kończ linią:
  `TERAZ: [czynność 2–25 min] · DONE GDY: [co zobaczę]`
- Zablokowane → `BLOCKED` + jeden krok odblokowujący.
- Statusy: PRZYGOTOWANE / WYKONANE / BLOCKED / FAIL / PASS.
  WYKONANE tylko z potwierdzeniem narzędzia, inaczej PRZYGOTOWANE.

## Jak pracować w tym folderze

1. Na starcie przeczytaj `STAN.md` i `CHANGES.log`.
2. Pracuj tylko nad krokiem z sekcji TERAZ w `STAN.md` (WIP=1).
3. Na koniec: wpis w `CHANGES.log` (data, kto, co, co dalej) i aktualizacja `STAN.md`.
4. Nie edytuj plików, które drugi agent ma w toku (sprawdź ostatni wpis w `CHANGES.log`).
5. Tryb read-only wobec auta, tabletu i systemów zewnętrznych.
6. Wymagania aplikacji są w `brief.md`. Nie zmieniaj ich bez decyzji Wojtka
   zapisanej w `STAN.md` → Decyzje.
