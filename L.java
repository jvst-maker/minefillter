package pl.example.chatfilter;

/** Tłumaczenia interfejsu. Kluczem jest napis po polsku. */
final class L {
    static final String[] CODES = {"PL", "EN", "DE", "FR", "ES", "IT"};
    static int language = 0;

    private static final String[][] TEXTS = {
        {"Filtrowane wiadomości", "Filtered messages", "Gefilterte Nachrichten", "Messages filtrés", "Mensajes filtrados", "Messaggi filtrati"},
        {"Szukaj po nicku lub słowie...", "Search by nick or word...", "Nach Name oder Wort suchen...", "Chercher un pseudo ou un mot...", "Buscar por nick o palabra...", "Cerca per nick o parola..."},
        {"Zapisani gracze", "Saved players", "Gespeicherte Spieler", "Joueurs enregistrés", "Jugadores guardados", "Giocatori salvati"},
        {"Zapisani gracze (kliknij, aby usunąć)", "Saved players (click to remove)", "Gespeicherte Spieler (Klick: löschen)", "Joueurs (cliquer pour retirer)", "Jugadores (clic para quitar)", "Giocatori (clic per rimuovere)"},
        {"Słowa filtra", "Filter words", "Filterwörter", "Mots filtrés", "Palabras filtradas", "Parole filtrate"},
        {"Historia kar", "Punishments", "Strafverlauf", "Sanctions", "Sanciones", "Sanzioni"},
        {"Historia kar (wysłane komendy)", "Punishments (sent commands)", "Strafverlauf (gesendete Befehle)", "Sanctions (commandes envoyées)", "Sanciones (comandos enviados)", "Sanzioni (comandi inviati)"},
        {"Ustawienia", "Settings", "Einstellungen", "Paramètres", "Ajustes", "Impostazioni"},
        {"Wyczyść", "Clear", "Leeren", "Effacer", "Borrar", "Svuota"},
        {"Zamknij", "Close", "Schließen", "Fermer", "Cerrar", "Chiudi"},
        {"Następna strona", "Next page", "Nächste Seite", "Page suivante", "Página siguiente", "Pagina seguente"},
        {"Wróć", "Back", "Zurück", "Retour", "Volver", "Indietro"},
        {"Dodaj", "Add", "Hinzufügen", "Ajouter", "Añadir", "Aggiungi"},
        {"Na pewno?", "Are you sure?", "Bist du sicher?", "Confirmer ?", "¿Seguro?", "Sei sicuro?"},
        {"Kara: ", "Punishment: ", "Strafe: ", "Sanction : ", "Sanción: ", "Sanzione: "},
        {"Kontekst wiadomości", "Message context", "Nachrichtenkontext", "Contexte du message", "Contexto del mensaje", "Contesto del messaggio"},
        {"Kopiuj", "Copy", "Kopieren", "Copier", "Copiar", "Copia"},
        {"Kopiuj dowód", "Copy proof", "Beweis kopieren", "Copier la preuve", "Copiar prueba", "Copia prova"},
        {"Skopiowano", "Copied", "Kopiert", "Copié", "Copiado", "Copiato"},
        {"Gracz", "Player", "Spieler", "Joueur", "Jugador", "Giocatore"},
        {"nieznany", "unknown", "unbekannt", "inconnu", "desconocido", "sconosciuto"},
        {"Data", "Date", "Datum", "Date", "Fecha", "Data"},
        {"Wiadomość", "Message", "Nachricht", "Message", "Mensaje", "Messaggio"},
        {"Ostatnia kara", "Last punishment", "Letzte Strafe", "Dernière sanction", "Última sanción", "Ultima sanzione"},
        {"Ukryj zakupy: ", "Hide buys: ", "Käufe aus: ", "Sans achats : ", "Sin compras: ", "No acquisti: "},
        {"Wiadomości prywatne: ", "Private messages: ", "Private Nachrichten: ", "Messages privés : ", "Mensajes privados: ", "Messaggi privati: "},
        {"Filtr prywatnych: ", "PM filter: ", "PN-Filter: ", "Filtre MP : ", "Filtro MP: ", "Filtro PM: "},
        {"KONSOLA", "CONSOLE", "KONSOLE", "CONSOLE", "CONSOLA", "CONSOLE"},
        {"Czat", "Chat", "Chat", "Chat", "Chat", "Chat"},
        {"Eksport do pliku", "Export to file", "Exportieren", "Exporter", "Exportar", "Esporta"},
        {"Błąd zapisu", "Save failed", "Speicherfehler", "Échec d'écriture", "Error al guardar", "Errore di salvataggio"},
        {"Komendy", "Commands", "Befehle", "Commandes", "Comandos", "Comandi"},
        {"Domyślne", "Defaults", "Standard", "Par défaut", "Por defecto", "Predefiniti"},
        {"Każda komenda musi zawierać {nick}", "Each command needs {nick}", "Jeder Befehl braucht {nick}", "Chaque commande doit avoir {nick}", "Cada comando necesita {nick}", "Ogni comando richiede {nick}"},
        {"Dźwięk: ", "Sound: ", "Ton: ", "Son : ", "Sonido: ", "Suono: "},
        {"Łapanie linków: ", "Links: ", "Links: ", "Liens : ", "Enlaces: ", "Link: "},
        {"Dźwięk i powiadomienie: ", "Sound and alert: ", "Ton und Hinweis: ", "Son et alerte : ", "Sonido y aviso: ", "Suono e avviso: "},
        {"WŁ", "ON", "AN", "OUI", "SÍ", "SÌ"},
        {"WYŁ", "OFF", "AUS", "NON", "NO", "NO"},
        {"Czasy, np. 1,5,10,30", "Durations, e.g. 1,5,10,30", "Zeiten, z. B. 1,5,10,30", "Durées, ex. 1,5,10,30", "Tiempos, ej. 1,5,10,30", "Durate, es. 1,5,10,30"},
        {"Zapisz", "Save", "Speichern", "Enregistrer", "Guardar", "Salva"},
        {"Skrót", "Short", "Kürzel", "Code", "Sigla", "Sigla"},
        {"Pełne zdanie powodu", "Full reason sentence", "Ganzer Begründungssatz", "Phrase complète du motif", "Frase completa del motivo", "Frase completa del motivo"},
        {"Notatka: ", "Note: ", "Notiz: ", "Note : ", "Nota: ", "Nota: "},
        {"Anuluj", "Cancel", "Abbrechen", "Annuler", "Cancelar", "Annulla"},
        {"WYŚLIJ", "SEND", "SENDEN", "ENVOYER", "ENVIAR", "INVIA"},
        {". wykroczenie", ". offence", ". Verstoß", ". infraction", ". infracción", ". infrazione"},
        {"Filtr", "Filter", "Filter", "Filtre", "Filtro", "Filtro"},
        {"Blokowane strony", "Blocked sites", "Gesperrte Seiten", "Sites bloqués", "Webs bloqueadas", "Siti bloccati"},
        {"Ukrywaj w czacie: ", "Hide in chat: ", "Im Chat aus: ", "Masquer du chat : ", "Ocultar en chat: ", "Nascondi in chat: "},
        {"SPRAWDZANIE", "CHECK", "PRÜFUNG", "VÉRIF", "REVISIÓN", "CONTROLLO"},
        {"Powody mutów", "Mute reasons", "Mute-Gründe", "Motifs de mute", "Motivos de mute", "Motivi mute"},
        {"Powody bana", "Ban reasons", "Bann-Gründe", "Motifs de ban", "Motivos de ban", "Motivi ban"},
        {"Wyjątki", "Exceptions", "Ausnahmen", "Exceptions", "Excepciones", "Eccezioni"},
        {"Wyjątki Auto-mute", "Auto-mute exceptions", "Auto-Mute-Ausnahmen", "Exceptions auto-mute", "Excepciones auto-mute", "Eccezioni auto-mute"},
        {"Ranga media", "Media rank", "Media-Rang", "Grade média", "Rango media", "Grado media"},
        {"Kolor: ", "Color: ", "Farbe: ", "Couleur : ", "Color: ", "Colore: "},
        {"żółty", "yellow", "gelb", "jaune", "amarillo", "giallo"},
        {"biały", "white", "weiß", "blanc", "blanco", "bianco"},
        {"czerwony", "red", "rot", "rouge", "rojo", "rosso"},
        {"zielony", "green", "grün", "vert", "verde", "verde"},
        {"błękitny", "aqua", "türkis", "turquoise", "celeste", "azzurro"},
        {"niebieski", "blue", "blau", "bleu", "azul", "blu"},
        {"różowy", "pink", "pink", "rose", "rosa", "rosa"},
        {"pomarańczowy", "orange", "orange", "orange", "naranja", "arancione"},
        {"Język", "Language", "Sprache", "Langue", "Idioma", "Lingua"}
    };

    static String t(String polish) {
        for (String[] row : TEXTS) {
            if (row[0].equals(polish)) return row[language];
        }
        return polish;
    }
}
