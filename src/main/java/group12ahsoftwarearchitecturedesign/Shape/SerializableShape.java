package group12ahsoftwarearchitecturedesign.Shape;

import java.util.Map;

/**
 * Interfaccia che definisce un contratto per oggetti {@code Shape} serializzabili.
 * <p>
 * Implementando questa interfaccia, una classe garantisce la possibilità
 * di convertire le proprie proprietà in una rappresentazione {@code Map}
 * che può essere facilmente serializzata (ad esempio in JSON).
 * </p>
 */
public interface SerializableShape {

    /**
     * Converte l'oggetto in una mappa serializzabile.
     * <p>
     * La mappa risultante contiene coppie chiave-valore che rappresentano
     * le proprietà rilevanti dell'oggetto da salvare o trasmettere.
     * </p>
     *
     * @return una {@code Map} contenente i dati dell'oggetto in formato serializzabile
     */
    Map<String, Object> toSerializableMap();
}


