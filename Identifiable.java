import java.io.Serializable;

/**
 * Any entity that can be stored in a Repository<T> must have a unique
 * integer id. This is what lets Repository<T> stay completely generic.
 */
public interface Identifiable extends Serializable {
    int getId();
}
