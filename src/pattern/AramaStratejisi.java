package pattern;

import model.Doktor;
import java.util.List;

public interface AramaStratejisi {
    List<Doktor> ara(String kriter);
}