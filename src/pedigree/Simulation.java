package pedigree;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Moteur de simulation d'événements discrets aléatoires pour l'évolution
 * d'une population de Sims selon le modèle de Gompertz-Makeham et un processus de Poisson.
 */
public class Simulation {
    public static final double DEFAULT_FIDELITY = 0.90;
    public static final double SAMPLE_INTERVAL = 100.0;

    private final AgeModel ageModel;
    private final double reproductionRate;
    private final double fidelity;
    private final Random rnd;

    /**
     * Enregistrement d'un point d'échantillonnage (temps, taille de la population vivante).
     */
    public record PopulationSample(double time, int size) {}

    /**
     * Initialise la simulation avec un taux de reproduction stabilisant la population.
     *
     * @param ageModel modèle de mortalité Gompertz-Makeham
     * @param fidelity probabilité de fidélité au partenaire précédent 
     * @param seed     graine pour le générateur aléatoire
     */
    public Simulation(AgeModel ageModel, double fidelity, long seed) {
        this.ageModel = ageModel;
        this.fidelity = fidelity;
        this.rnd = new Random(seed);
        double span = ageModel.expectedParenthoodSpan(Sim.MIN_MATING_AGE_F, Sim.MAX_MATING_AGE_F);
        this.reproductionRate = 2.0 / span;
    }

    /**
     * Constructeur avec paramètres par défaut (fidélité 90%, graine aléatoire).
     */
    public Simulation(AgeModel ageModel) {
        this(ageModel, DEFAULT_FIDELITY, System.nanoTime());
    }

    /**
     * Exécute la simulation jusqu'à tMax avec n fondateurs initiaux.
     *
     * @param n       taille initiale de la population fondatrice (à t = 0)
     * @param tMax    temps maximal de simulation
     * @param samples liste dans laquelle ajouter la taille de population tous les 100 ans (peut être null)
     * @return la liste des Sims encore vivants à l'instant tMax
     */
    public List<Sim> simulate(int n, double tMax, List<PopulationSample> samples) {
        MinHeap<Event> eventQ = new MinHeap<>();      
        MinHeap<Sim> livingPopulation = new MinHeap<>();

        // Création des n fondateurs à t = 0.0
        for (int i = 0; i < n; i++) {
            Sim.Sex sex;
            if (rnd.nextBoolean()) {
                sex = Sim.Sex.F;
            } else {
                sex = Sim.Sex.M;
            }
            Sim founder = new Sim(sex);
            eventQ.insert(new Event(founder, Event.Type.BIRTH, 0.0));
        }

        double nextSampleTime = 0.0;

        while (!eventQ.isEmpty()) {
            Event e = eventQ.deleteMin();

            if (e.time > tMax) {
                while (samples != null && nextSampleTime <= tMax) {
                    purgeDead(livingPopulation, nextSampleTime);
                    samples.add(new PopulationSample(nextSampleTime, livingPopulation.size()));
                    nextSampleTime += SAMPLE_INTERVAL;
                }
                break;
            }

            // Échantillonnage de la population chaque 100 ans avant de traiter l'événement courant
            while (samples != null && nextSampleTime <= e.time) {
                purgeDead(livingPopulation, nextSampleTime);
                samples.add(new PopulationSample(nextSampleTime, livingPopulation.size()));
                nextSampleTime += SAMPLE_INTERVAL;
            }

            // Ignorer l'événement si le sujet est déjà mort 
            if (e.type != Event.Type.DEATH && e.time >= e.subject.getDeathTime()) {
                continue;
            }

            switch (e.type) {
                case BIRTH -> handleBirth(e.subject, e.time, eventQ, livingPopulation);
                case DEATH -> purgeDead(livingPopulation, e.time);
                case MATING -> handleMating(e.subject, e.time, eventQ, livingPopulation);
            }
        }

        // Purge finale à tMax pour ne retourner que les Sims réellement vivants à tMax
        purgeDead(livingPopulation, tMax);

        List<Sim> survivors = new ArrayList<>(livingPopulation.size());
        for (int i = 0; i < livingPopulation.size(); i++) {
            survivors.add(livingPopulation.get(i));
        }
        return survivors;
    }

    /**
     * Traite la naissance d'un Sim x à l'instant t :
     * [n1] Planifie sa mort selon Gompertz-Makeham.
     * [n2] Si c'est une femme, planifie sa première tentative de reproduction.
     * [n3] L'ajoute à la population vivante.
     */
    private void handleBirth(Sim x, double t, MinHeap<Event> eventQ, MinHeap<Sim> livingPopulation) {
        double lifespan = ageModel.randomAge(rnd);
        double deathTime = t + lifespan;
        x.setDeathTime(deathTime);

        eventQ.insert(new Event(x, Event.Type.DEATH, deathTime));

        if (x.getSex() == Sim.Sex.F) {
            double waitTime = AgeModel.randomWaitingTime(rnd, reproductionRate);
            eventQ.insert(new Event(x, Event.Type.MATING, t + waitTime));
        }

        livingPopulation.insert(x);
    }

    /**
     * Traite un événement de reproduction pour la mère x à l'instant t :
     * [r1] Vérifie qu'elle est vivante.
     * [r2] Si elle est en âge de procréer, choisit un père y, crée le bébé et met à jour les partenaires.
     * [r3] Planifie le prochain événement de reproduction de x.
     */
    private void handleMating(Sim x, double t, MinHeap<Event> eventQ, MinHeap<Sim> livingPopulation) {
        if (t >= x.getDeathTime()) {
            return;
        }

        if (x.isMatingAge(t)) {
            // S'assurer que le tas ne contient que des individus vivants avant de tirer un père
            purgeDead(livingPopulation, t);

            Sim y = chooseFather(x, t, livingPopulation);
            if (y != null) {
                Sim.Sex babySex = rnd.nextBoolean() ? Sim.Sex.F : Sim.Sex.M;
                Sim baby = new Sim(x, y, t, babySex);
                eventQ.insert(new Event(baby, Event.Type.BIRTH, t));

                // Enregistrer x et y comme derniers partenaires l'un de l'autre
                x.setMate(y);
                y.setMate(x);
            }
        }

        // Planifier le prochain événement de reproduction (même si x n'était pas encore en âge)
        double nextWait = AgeModel.randomWaitingTime(rnd, reproductionRate);
        eventQ.insert(new Event(x, Event.Type.MATING, t + nextWait));
    }

    /**
     * Sélectionne un père y pour la mère x à l'instant t selon les règles de paternité [p1] et [p2].
     */
    private Sim chooseFather(Sim x, double t, MinHeap<Sim> livingPopulation) {
        boolean inRelationship = x.isInARelationship(t);

        // [p1.1] Si x est en relation fidèle avec un partenaire vivant et en âge de procréer
        if (inRelationship && rnd.nextDouble() <= fidelity) {
            Sim previousMate = x.getMate();
            if (previousMate != null && previousMate.isMatingAge(t)) {
                return previousMate;
            }
        }

        // Vérifier qu'il existe au moins un homme éligible pour éviter une boucle infinie
        if (!hasEligibleFather(livingPopulation, t)) {
            return null;
        }

        // [p1.2] ou [p2] : sollicitation uniforme parmi les Sims vivants
        Sim y = null;
        int popSize = livingPopulation.size();
        while (y == null) {
            Sim z = livingPopulation.get(rnd.nextInt(popSize));
            if (z.getSex() == Sim.Sex.M && z.isMatingAge(t)) {
                // z accepte toujours si x est déjà en relation (infidèle),
                // ou si z n'est pas en relation, ou avec probabilité (1 - fidelity)
                if (inRelationship || !z.isInARelationship(t) || rnd.nextDouble() > fidelity) {
                    y = z;
                }
            }
        }
        return y;
    }

    /**
     * Retire du tas tous les Sims dont la date de décès est passée ou égale à currentTime.
     */
    private void purgeDead(MinHeap<Sim> livingPopulation, double currentTime) {
        while (!livingPopulation.isEmpty() && livingPopulation.peekMin().getDeathTime() <= currentTime) {
            livingPopulation.deleteMin();
        }
    }

    /**
     * Vérifie la présence d'au moins un homme vivant en âge de se reproduire.
     */
    private boolean hasEligibleFather(MinHeap<Sim> livingPopulation, double t) {
        for (int i = 0; i < livingPopulation.size(); i++) {
            Sim s = livingPopulation.get(i);
            if (s.getSex() == Sim.Sex.M && s.isMatingAge(t)) {
                return true;
            }
        }
        return false;
    }
}