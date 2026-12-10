package TheaterSystem.theater;

/**
 * Marks theaters that always show two movies for the price of one
 * (outdoor and drive-in). Indoor theaters do not implement this.
 */
public interface DoubleFeature {
    int FEATURES_PER_TICKET = 2;

    default String describeDoubleFeature() {
        return "Double feature: " + FEATURES_PER_TICKET
                + " movies back-to-back for the price of one";
    }
}
