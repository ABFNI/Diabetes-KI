public class NeuralNetwork {

    private double[][] weightsInputHidden;
    private double[][] weightsHiddenOutput;
    private double[] biasHidden;
    private double[] biasOutput;

    private int inputSize;
    private int hiddenSize;
    private int outputSize;
    private double learningRate;

    public NeuralNetwork(int inputSize, int hiddenSize, int outputSize, double learningRate) {
        this.inputSize    = inputSize;
        this.hiddenSize   = hiddenSize;
        this.outputSize   = outputSize;
        this.learningRate = learningRate;

        weightsInputHidden  = new double[inputSize][hiddenSize];
        weightsHiddenOutput = new double[hiddenSize][outputSize];
        biasHidden          = new double[hiddenSize];
        biasOutput          = new double[outputSize];

        // Zufaellige Startgewichte zwischen -1 und 1
        for (int i = 0; i < inputSize; i++)
            for (int j = 0; j < hiddenSize; j++)
                weightsInputHidden[i][j] = (Math.random() - 0.5) * 2;

        for (int j = 0; j < hiddenSize; j++)
            for (int k = 0; k < outputSize; k++)
                weightsHiddenOutput[j][k] = (Math.random() - 0.5) * 2;
    }

    // ---- Aktivierungsfunktion ----
    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }

    private double sigmoidAbleitung(double aktivierung) {
        return aktivierung * (1.0 - aktivierung);
    }

    // ---- Vorwaertsdurchlauf ----
    private double[] hidden(double[] input) {
        double[] h = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double summe = biasHidden[j];
            for (int i = 0; i < inputSize; i++)
                summe += input[i] * weightsInputHidden[i][j];
            h[j] = sigmoid(summe);
        }
        return h;
    }

    public double[] forward(double[] input) {
        double[] h   = hidden(input);
        double[] out = new double[outputSize];
        for (int k = 0; k < outputSize; k++) {
            double summe = biasOutput[k];
            for (int j = 0; j < hiddenSize; j++)
                summe += h[j] * weightsHiddenOutput[j][k];
            out[k] = sigmoid(summe);
        }
        return out;
    }

    // ---- Training (Backpropagation) ----
    public void trainieren(double[] input, double[] ziel) {
        // Vorwaertsdurchlauf
        double[] h   = hidden(input);
        double[] out = new double[outputSize];
        for (int k = 0; k < outputSize; k++) {
            double summe = biasOutput[k];
            for (int j = 0; j < hiddenSize; j++)
                summe += h[j] * weightsHiddenOutput[j][k];
            out[k] = sigmoid(summe);
        }

        // Fehler Ausgabeschicht
        double[] outputDelta = new double[outputSize];
        for (int k = 0; k < outputSize; k++)
            outputDelta[k] = (ziel[k] - out[k]) * sigmoidAbleitung(out[k]);

        // Fehler versteckte Schicht
        double[] hiddenDelta = new double[hiddenSize];
        for (int j = 0; j < hiddenSize; j++) {
            double fehler = 0;
            for (int k = 0; k < outputSize; k++)
                fehler += outputDelta[k] * weightsHiddenOutput[j][k];
            hiddenDelta[j] = fehler * sigmoidAbleitung(h[j]);
        }

        // Gewichte versteckt -> Ausgabe anpassen
        for (int j = 0; j < hiddenSize; j++)
            for (int k = 0; k < outputSize; k++)
                weightsHiddenOutput[j][k] += learningRate * outputDelta[k] * h[j];

        for (int k = 0; k < outputSize; k++)
            biasOutput[k] += learningRate * outputDelta[k];

        // Gewichte Eingabe -> versteckt anpassen
        for (int i = 0; i < inputSize; i++)
            for (int j = 0; j < hiddenSize; j++)
                weightsInputHidden[i][j] += learningRate * hiddenDelta[j] * input[i];

        for (int j = 0; j < hiddenSize; j++)
            biasHidden[j] += learningRate * hiddenDelta[j];
    }

    // ---- Vorhersage ----
    public boolean vorhersage(double[] input) {
        return forward(input)[0] > 0.5;
    }

    public double wahrscheinlichkeit(double[] input) {
        return forward(input)[0];
    }

    public int getHiddenSize() {
        return hiddenSize;
    }
}
