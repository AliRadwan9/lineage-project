package pedigree;

/**
 * Représente un événement discret (naissance, mort ou reproduction)
 * appliqué à un Sim à un instant donné.
 */
public class Event implements Comparable<Event> {
    public enum Type {
        BIRTH, DEATH, MATING
    }

    public final Sim subject;
    public final Type type;
    public final double time;

    public Event(Sim subject, Type type, double time) {
        if (subject == null || type == null) {
            throw new IllegalArgumentException("Le sujet et le type de l'événement ne peuvent pas être null.");
        }
        this.subject = subject;
        this.type = type;
        this.time = time;
    }

    @Override
    public int compareTo(Event other) {
        return Double.compare(this.time, other.time);
    }

    @Override
    public String toString() {
        return String.format("Event[%s, %s, t=%.4f]", type, subject.identString(), time);
    }
}