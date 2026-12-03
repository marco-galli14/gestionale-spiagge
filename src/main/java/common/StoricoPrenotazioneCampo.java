package common;

import java.time.LocalDate;
import java.time.LocalTime;

public record StoricoPrenotazioneCampo(String cf, String nome, String cognome, int codPrenotazioneCampo,
                                        LocalDate dataPrenotazione, LocalTime oraInizio, LocalTime oraFine, String nomeCampo) {
}
