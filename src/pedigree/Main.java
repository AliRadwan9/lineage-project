package pedigree;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Point d'entrée de l'application en ligne de commande.
 * Usage : java -cp ... pedigree.Main <n> <tMax>
 */
public class Main {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage : java pedigree.Main <n> <tMax>");
            System.exit(1);
        }

        int n;
        double tMax;
        try {
            n = Integer.parseInt(args[0]);
            tMax = Double.parseDouble(args[1]);
            if (n <= 0 || tMax <= 0) {
                throw new IllegalArgumentException("n et tMax doivent être strictement positifs.");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Erreur dans les arguments : " + e.getMessage());
            System.exit(1);
            return;
        }

        // Exécution de la simulation avec échantillonnage tous les 100 ans
        AgeModel ageModel = new AgeModel();
        Simulation simulation = new Simulation(ageModel);
        List<Simulation.PopulationSample> populationSamples = new ArrayList<>();
        List<Sim> survivors = simulation.simulate(n, tMax, populationSamples);

        // Calcul des points de coalescence (aïeux = M, aïeules = F)
        List<Coalescence.Point> paternalLineages = Coalescence.compute(survivors, Sim.Sex.M);
        List<Coalescence.Point> maternalLineages = Coalescence.compute(survivors, Sim.Sex.F);

        // Compter le nombre initial d'hommes et de femmes à tMax pour le point de départ (tMax, n)
        int initialMales = 0;
        int initialFemales = 0;
        for (Sim s : survivors) {
            if (s.getSex() == Sim.Sex.M) initialMales++;
            else if (s.getSex() == Sim.Sex.F) initialFemales++;
        }

        // Affichage des 3 séries sur la sortie standard
        printSeries(tMax, populationSamples, initialMales, paternalLineages, initialFemales, maternalLineages);
    }

    private static void printSeries(
            double tMax,
            List<Simulation.PopulationSample> populationSamples,
            int initialMales,
            List<Coalescence.Point> paternalLineages,
            int initialFemales,
            List<Coalescence.Point> maternalLineages) {

        System.out.println("# SERIE 1 : POPULATION (temps\ttaille)");
        for (Simulation.PopulationSample sample : populationSamples) {
            System.out.printf(Locale.US, "%.2f\t%d%n", sample.time(), sample.size());
        }

        System.out.println();
        System.out.println("# SERIE 2 : AIEUX / LIGNEES PATERNELLES (temps\tlignees)");
        System.out.printf(Locale.US, "%.4f\t%d%n", tMax, initialMales);
        for (Coalescence.Point pt : paternalLineages) {
            System.out.printf(Locale.US, "%.4f\t%d%n", pt.time, pt.lineages);
        }

        System.out.println();
        System.out.println("# SERIE 3 : AIEULES / LIGNEES MATERNELLES (temps\tlignees)");
        System.out.printf(Locale.US, "%.4f\t%d%n", tMax, initialFemales);
        for (Coalescence.Point pt : maternalLineages) {
            System.out.printf(Locale.US, "%.4f\t%d%n", pt.time, pt.lineages);
        }
    }
}