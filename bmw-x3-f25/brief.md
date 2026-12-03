# Brief — aplikacja diagnostyki BMW X3 xDrive20d F25 (2013) na tablecie

Źródło wymagań: prompt Wojtka w ChatGPT (sesja „Work", 27.11.2026).

## Cel

Interaktywna aplikacja do zaplanowania, zbudowania i sprawdzenia widoku
diagnostyki auta na używanym tablecie. Prowadzi przez dokładnie jeden aktywny
krok (WIP=1). Tryb read-only na starcie.

## Widoki

1. **Dzisiaj** — status PRZYGOTOWANE / WYKONANE / BLOCKED / FAIL / PASS,
   jeden konkretny następny krok, rejestr blokerów i decyzji, historia PASS/FAIL.
2. **Konfiguracja auta** — pola: model, rocznik, silnik, skrzynia, system audio,
   używany tablet, aplikacja diagnostyczna, wymagane adaptery i przewody.
3. **Dane na ekranie** — zaznaczanie, co pokazywać: komputer pokładowy, chwilowe
   spalanie, średnie spalanie, zasięg, prędkość, obroty, temperatura, błędy,
   inne parametry dostępne po połączeniu z autem.

Każda informacja o aucie: **potwierdzona** albo **niepotwierdzona**, z podanym
źródłem lub sposobem weryfikacji.

## Konfiguracja auta (stan wiedzy)

| Pole | Wartość | Status | Źródło / weryfikacja |
| --- | --- | --- | --- |
| Model | BMW X3 F25 | potwierdzone | Wojtek |
| Wersja | xDrive20d | potwierdzone | Wojtek |
| Rocznik | 2013 | potwierdzone | Wojtek |
| Silnik | ZAŁOŻENIE: N47D20, 2.0 diesel | niepotwierdzone | sprawdzić po VIN (dowód rejestracyjny) |
| Skrzynia | — | brak danych | dowód rejestracyjny / Wojtek |
| System audio | — | brak danych | Wojtek |
| Tablet | Samsung Galaxy Tab A11 (8.7", 1340×800, SM-X135F) | potwierdzone | Wojtek + odczyt ADB (`SM_X135F`) |
| Car Launcher | Amber Cockpit (`launcher/`, Kotlin + Jetpack Compose) | potwierdzone | zbudowano APK i uruchomiono na SM-X135F |
| Aplikacja diagnostyczna | — | brak danych | do wyboru |
| Adaptery / przewody | — | brak danych | zależy od aplikacji |

## Co już powstało w ChatGPT Sites (27.11.2026, do przeniesienia do `app/`)

- interfejs użytkownika w `index.html`
- modale: źródło wariantu i układu + obsługa błędów
- formularze i dialogi aplikacji
- zasoby graficzne i fonty, hero mobilny, sylwetka głównej grafiki
- uproszczone porównanie zestawów
- stan demonstracyjny i stopka panelu
- przetestowane escape wartości `data.id`
- zatwierdzona diagnostyka A11 i przygotowanie testów końcowych

Nie budować tego drugi raz od zera.
