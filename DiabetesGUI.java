import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Diabetes-Vorhersage mit grafischer Oberfläche (Java Swing).
 * Startet das Training automatisch beim Öffnen.
 * Benoetigt: NeuralNetwork.java, DataLoader.java, diabetes.csv
 *
 * --- Parameter zum Experimentieren ---
 * HIDDEN_NEURONEN : Anzahl Neuronen in der versteckten Schicht
 * LERNRATE        : Lerngeschwindigkeit (0.001 bis 0.9)
 * EPOCHEN         : Anzahl Trainingsdurchläufe
 */
public class DiabetesGUI extends JFrame implements ActionListener {

    // ========== HIER KOENNT IHR EXPERIMENTIEREN ==========
    static final int    HIDDEN_NEURONEN = 10;
    static final double LERNRATE        = 0.05;
    static final int    EPOCHEN         = 1000;
    // ======================================================

    // Eingabefelder
    private JTextField tfSchwanger, tfBlutzucker, tfBlutdruck;
    private JTextField tfHautfalte, tfInsulin,    tfBMI;
    private JTextField tfVorbelastung, tfAlter;

    // Ergebnis-Anzeige
    private JLabel lblErgebnis;
    private JLabel lblStatus;

    // KI-Komponenten
    private NeuralNetwork netz;
    private DataLoader    loader;

    // -------------------------------------------------------
    public DiabetesGUI() {
        setTitle("Diabetes-KI  |  Neuronales Netz");
        setSize(520, 500);
        setLocation(300, 150);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        Container c = getContentPane();
        c.setLayout(new BorderLayout());

        // --- NORTH: Titelleiste ---
        JLabel titel = new JLabel("Diabetes-Vorhersage mit Neuronalen Netzen",
                                  JLabel.CENTER);
        titel.setFont(new Font("SansSerif", Font.BOLD, 15));
        titel.setForeground(Color.WHITE);
        titel.setBackground(new Color(41, 128, 185));
        titel.setOpaque(true);
        titel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        c.add(titel, BorderLayout.NORTH);

        // --- CENTER: Eingabefelder im GridLayout ---
        JPanel eingabe = new JPanel(new GridLayout(9, 2, 8, 8));
        eingabe.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        eingabe.setBackground(new Color(245, 246, 250));

        tfSchwanger    = addZeile(eingabe, "Schwangerschaften (0 wenn männlich):");
        tfBlutzucker   = addZeile(eingabe, "Blutzucker (mg/dL):");
        tfBlutdruck    = addZeile(eingabe, "Blutdruck (mmHg):");
        tfHautfalte    = addZeile(eingabe, "Hautfaltendicke Trizeps (mm):");
        tfInsulin      = addZeile(eingabe, "Insulinwert (µU/ml, 0=unbekannt):");
        tfBMI          = addZeile(eingabe, "BMI (Gewicht kg / Größe m²):");
        tfVorbelastung = addZeile(eingabe, "Familiäre Vorbelastung (0.0–2.5):");
        tfAlter        = addZeile(eingabe, "Alter:");

        // Buttons
        JButton btnDiagnose  = new JButton("Diagnose starten");
        btnDiagnose.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDiagnose.setBackground(new Color(41, 128, 185));
        btnDiagnose.setForeground(Color.WHITE);
        btnDiagnose.setFocusPainted(false);
        btnDiagnose.addActionListener(this);

        JButton btnReset = new JButton("Zurücksetzen");
        btnReset.setFont(new Font("SansSerif", Font.PLAIN, 13));
        btnReset.setFocusPainted(false);
        btnReset.addActionListener(e -> felder_zuruecksetzen());

        eingabe.add(btnDiagnose);
        eingabe.add(btnReset);
        c.add(eingabe, BorderLayout.CENTER);

        // --- SOUTH: Ergebnis + Statuszeile ---
        JPanel sued = new JPanel(new BorderLayout());

        lblErgebnis = new JLabel("Bitte Werte eingeben.", JLabel.CENTER);
        lblErgebnis.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblErgebnis.setOpaque(true);
        lblErgebnis.setBackground(new Color(189, 195, 199));
        lblErgebnis.setForeground(Color.WHITE);
        lblErgebnis.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));

        lblStatus = new JLabel("Training läuft ...", JLabel.CENTER);
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblStatus.setForeground(new Color(100, 100, 100));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));

        sued.add(lblErgebnis, BorderLayout.CENTER);
        sued.add(lblStatus,   BorderLayout.SOUTH);
        c.add(sued, BorderLayout.SOUTH);

        setVisible(true);

        // Training im Hintergrund starten
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            protected Void doInBackground() {
                ladeUndTrainiere();
                return null;
            }
            protected void done() {
                // Genauigkeit berechnen
                double[][] nd = loader.normalisieren();
                double[]   lb = loader.getLabels();
                int richtig = 0;
                for (int i = 0; i < nd.length; i++) {
                    if (netz.vorhersage(nd[i]) == (lb[i] > 0.5)) richtig++;
                }
                int pct = richtig * 100 / nd.length;
                lblStatus.setText("Training abgeschlossen  |  Datensätze: "
                        + nd.length + "  |  Trainingsgenauigkeit: " + pct + "%"
                        + "  |  Neuronen: " + HIDDEN_NEURONEN
                        + "  |  Epochen: " + EPOCHEN);
                lblErgebnis.setText("Bereit – Werte eingeben und Diagnose starten.");
                lblErgebnis.setBackground(new Color(189, 195, 199));
            }
        };
        worker.execute();
    }

    // Hilfsmethode: Label + Textfeld einer Zeile hinzufügen
    private JTextField addZeile(JPanel panel, String beschriftung) {
        JLabel lbl = new JLabel(beschriftung);
        lbl.setHorizontalAlignment(JLabel.RIGHT);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(lbl);

        JTextField tf = new JTextField("0");
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(tf);
        return tf;
    }

    private void felder_zuruecksetzen() {
        for (JTextField tf : new JTextField[]{
                tfSchwanger, tfBlutzucker, tfBlutdruck, tfHautfalte,
                tfInsulin, tfBMI, tfVorbelastung, tfAlter}) {
            tf.setText("0");
        }
        lblErgebnis.setText("Bereit – Werte eingeben und Diagnose starten.");
        lblErgebnis.setBackground(new Color(189, 195, 199));
        lblErgebnis.setForeground(Color.WHITE);
    }

    // Netz laden und trainieren
    private void ladeUndTrainiere() {
        loader = new DataLoader("diabetes.csv");
        double[][] normDaten = loader.normalisieren();
        double[]   labels    = loader.getLabels();
        netz = new NeuralNetwork(8, HIDDEN_NEURONEN, 1, LERNRATE);
        for (int e = 0; e < EPOCHEN; e++)
            for (int i = 0; i < normDaten.length; i++)
                netz.trainieren(normDaten[i], new double[]{ labels[i] });
    }

    // Button-Klick: Diagnose starten
    public void actionPerformed(ActionEvent e) {
        if (netz == null) {
            lblErgebnis.setText("Bitte warten – Training läuft noch ...");
            return;
        }
        try {
            double[] eingabe = {
                Double.parseDouble(tfSchwanger.getText()),
                Double.parseDouble(tfBlutzucker.getText()),
                Double.parseDouble(tfBlutdruck.getText()),
                Double.parseDouble(tfHautfalte.getText()),
                Double.parseDouble(tfInsulin.getText()),
                Double.parseDouble(tfBMI.getText()),
                Double.parseDouble(tfVorbelastung.getText()),
                Double.parseDouble(tfAlter.getText())
            };

            double[] normEingabe   = loader.eingabeNormalisieren(eingabe);
            double   wahrscheinl   = netz.wahrscheinlichkeit(normEingabe);
            boolean  hatDiabetes   = netz.vorhersage(normEingabe);

            if (hatDiabetes) {
                lblErgebnis.setBackground(new Color(192, 57, 43));
                lblErgebnis.setForeground(Color.WHITE);
                lblErgebnis.setText(String.format(
                        "Diabetes wahrscheinlich  –  Risiko: %.1f%%", wahrscheinl * 100));
            } else {
                lblErgebnis.setBackground(new Color(39, 174, 96));
                lblErgebnis.setForeground(Color.WHITE);
                lblErgebnis.setText(String.format(
                        "Kein Diabetes erkannt  –  Risiko: %.1f%%", wahrscheinl * 100));
            }

        } catch (NumberFormatException ex) {
            lblErgebnis.setBackground(new Color(230, 126, 34));
            lblErgebnis.setForeground(Color.WHITE);
            lblErgebnis.setText("Fehler: Bitte nur Zahlen eingeben!");
        }
    }

    public static void main(String[] args) {
        new DiabetesGUI();
    }
}
