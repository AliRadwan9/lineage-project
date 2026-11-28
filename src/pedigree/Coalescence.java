package pedigree;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Calcule les points de coalescence des lignées maternelles (F) ou paternelles (M)
 * en remontant le temps depuis une population vivante.
 */
public class Coalescence {

    /**
     * Représente un événement de coalescence :
     * au temps 'time', le nombre de lignées distinctes passe à 'lineages'.
     */
    public static class Point {
        public final double time;
        public final int lineages;

        public Point(double time, int lineages) {
            this.time = time;
            this.lineages = lineages;
        }

        @Override
        public String toString() {
            return time + "\t" + lineages;
        }
    }

    /**
     * Remonte les lignées d'un sexe donné et retourne la liste chronologique inverse
     * des points de coalescence (du plus récent au plus ancien).
     *
     * @param population individus vivants à la fin de la simulation
     * @param sex        Sim.Sex.F pour les lignées maternelles, Sim.Sex.M pour les paternelles
     * @return liste des points (temps, nombre de lignées restantes)
     */
    public static List<Point> compute(Collection<Sim> population, Sim.Sex sex) {
        // Max-tas sur la date de naissance : deleteMin() sort toujours le plus jeune
        MinHeap<Sim> heap = new MinHeap<>((a, b) -> Double.compare(b.getBirthTime(), a.getBirthTime()));
        Set<Sim> inHeap = new HashSet<>(); // pour savoir si un element est deja dans le tas
        // on classe le personne selon leur sex et voit il ne sont pas deja la
        for (Sim s : population) {
            if (s != null && s.getSex() == sex && !inHeap.contains(s)) {
                inHeap.add(s);
                heap.insert(s);
            }
        }

        List<Point> points = new ArrayList<>();

        // Tant qu'il reste au moins 2 lignées distinctes
        while (heap.size() > 1) {
            Sim youngest = heap.deleteMin();
            inHeap.remove(youngest);
            // si on la lignee feminin on prend la mere sinon le pere
            Sim parent = (sex == Sim.Sex.F) ? youngest.getMother() : youngest.getFather();

            // Si on atteint un fondateur (parent == null, né à 0.0),
            // tous les individus restants dans le tas sont aussi des fondateurs : aucune fusion possible.
            if (parent == null) {
                break;
            }
            // on prend tout les enfant associer ce parent
            if (inHeap.contains(parent)) {
                // Coalescence : ce parent porte déjà une autre lignée active dans le tas
                points.add(new Point(youngest.getBirthTime(), heap.size()));
            } else {
                // Pas de fusion : la lignée continue via le parent
                inHeap.add(parent);
                heap.insert(parent);
            }
        }

        return points;
    }}