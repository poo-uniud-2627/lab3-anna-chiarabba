// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati
    private final Griglia<Griglia<Segno>> trisGrande;
    private Segno turno;
    private int rigaTris;
    private int colonnaTris;
    private boolean finita = false;

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        trisGrande = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                trisGrande.metti(r, c, new Griglia<>(3,3));
            }
        }

        turno = Segno.X;
        rigaTris = -1;
        colonnaTris = -1;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        return trisGrande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        return trisGrande.get(rigaGrande, colonnaGrande).tris();
    }

    private boolean stessaLinea(Segno a, Segno b, Segno c) {
        return a != null && a == b && b == c;
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        // Righe
        for (int r = 0; r < 3; r++) {
            Segno primo = getVincitore(r, 0);
            if (stessaLinea(primo, getVincitore(r, 1), getVincitore(r, 2))) {
                return primo;
            }
        }

        // Colonne
        for (int c = 0; c < 3; c++) {
            Segno primo = getVincitore(0, c);
            if (stessaLinea(primo, getVincitore(1, c), getVincitore(2, c))) {
                return primo;
            }
        }

        // Diagonali
        Segno primo = getVincitore(0, 0);
        if (stessaLinea(primo, getVincitore(1, 1), getVincitore(2, 2))) {
            return primo;
        }

        primo = getVincitore(0, 2);
        if (stessaLinea(primo, getVincitore(1, 1), getVincitore(2, 0))) {
            return primo;
        }

        return null;
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        return finita;
    }

    private boolean trisPiccoloGiocabile(int riga, int colonna) {
        return getVincitore(riga, colonna) == null
            && !trisGrande.get(riga, colonna).isPiena();
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (rigaGrande < 0 || rigaGrande > 2 || colonnaGrande < 0 || colonnaGrande > 2 || riga < 0 || riga > 2 || colonna < 0 || colonna > 2) {
            return false;
        }

        if (isFinita() || get(rigaGrande, colonnaGrande, riga, colonna) != null || !trisPiccoloGiocabile(rigaGrande, colonnaGrande)) {
            return false;
        }

        if (rigaTris == -1) {
            return true;
        }

        if (trisPiccoloGiocabile(rigaTris, colonnaTris)) {
            return rigaGrande == rigaTris && colonnaGrande == colonnaTris;
        }
        return true;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("Mossa non valida");
        }

        trisGrande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turno);

        // La casella giocata determina il tris piccolo di destinazione.
        rigaTris = riga;
        colonnaTris = colonna;

        // Passa il turno all'altro segno.
        turno = (turno == Segno.X) ? Segno.O : Segno.X;

        if (getVincitore() != null) {
            finita = true;
            return;
        }

        // Se non esiste più alcuna mossa valida, la partita è finita pari.
        for (int rg = 0; rg < 3; rg++) {
            for (int cg = 0; cg < 3; cg++) {
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < 3; c++) {
                        if (isValida(rg, cg, r, c)) {
                            return;
                        }
                    }
                }
            }
        }

        finita = true;
    }
}
