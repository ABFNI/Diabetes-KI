import java.io.*;
import java.util.*;

public class DataLoader {

    private double[][] daten;
    private double[]   labels;
    private double[]   min;
    private double[]   max;

    public DataLoader(String dateiname) {
        ladeCSV(dateiname);
    }

    private void ladeCSV(String dateiname) {
        List<double[]> zeilen    = new ArrayList<>();
        List<Double>   labelListe = new ArrayList<>();

        try {
            BufferedReader br = new BufferedReader(new FileReader(dateiname));
            br.readLine(); // Kopfzeile ueberspringen

            String zeile;
            while ((zeile = br.readLine()) != null) {
                zeile = zeile.trim();
                if (zeile.isEmpty()) continue;

                String[] teile = zeile.split(",");
                if (teile.length < 9) continue;

                double[] werte = new double[8];
                for (int i = 0; i < 8; i++)
                    werte[i] = Double.parseDouble(teile[i].trim());

                zeilen.add(werte);
                labelListe.add(Double.parseDouble(teile[8].trim()));
            }
            br.close();

        } catch (Exception e) {
            System.out.println("Fehler beim Laden der CSV: " + e.getMessage());
            return;
        }

        // Listen in Arrays umwandeln
        daten  = new double[zeilen.size()][];
        for (int i = 0; i < zeilen.size(); i++) daten[i] = zeilen.get(i);

        labels = new double[labelListe.size()];
        for (int i = 0; i < labelListe.size(); i++) labels[i] = labelListe.get(i);

        // Min/Max fuer Normalisierung berechnen
        min = new double[8];
        max = new double[8];
        Arrays.fill(min, Double.MAX_VALUE);
        Arrays.fill(max, -Double.MAX_VALUE);

        for (double[] r : zeilen) {
            for (int j = 0; j < 8; j++) {
                if (r[j] < min[j]) min[j] = r[j];
                if (r[j] > max[j]) max[j] = r[j];
            }
        }

        System.out.println("Datensatz geladen: " + daten.length + " Eintraege");
    }

    public double[][] normalisieren() {
        double[][] ergebnis = new double[daten.length][8];
        for (int i = 0; i < daten.length; i++)
            for (int j = 0; j < 8; j++)
                ergebnis[i][j] = (daten[i][j] - min[j]) / (max[j] - min[j] + 1e-8);
        return ergebnis;
    }

    public double[] eingabeNormalisieren(double[] eingabe) {
        double[] norm = new double[8];
        for (int j = 0; j < 8; j++)
            norm[j] = (eingabe[j] - min[j]) / (max[j] - min[j] + 1e-8);
        return norm;
    }

    public double[][] getDaten()   { return daten;  }
    public double[]   getLabels()  { return labels; }
    public double[]   getMin()     { return min;    }
    public double[]   getMax()     { return max;    }
}
