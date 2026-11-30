import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Holds the starting layout of the world: the home, the 10 factories (Appendix C of the specifications)
 * and the 16 houses with their orders (Appendix D).
 *
 * <p>Locations are given in the specifications as a row and column of the final 15x15 world (row 0 is the
 * top row, column 0 the leftmost column); they are converted here to coordinates relative to the home.</p>
 */
public final class GameData {
    private static final CandyType GUMMY = CandyType.GUMMY;
    private static final CandyType LOLLIPOP = CandyType.LOLLIPOP;
    private static final CandyType MARSHMALLOW = CandyType.MARSHMALLOW;
    private static final CandyType PASTILLAS = CandyType.PASTILLAS;
    private static final CandyType YEMA = CandyType.YEMA;
    private static final CandyType POLVORON = CandyType.POLVORON;

    /** The nine flavors that "all flavors" refers to in Appendix C. */
    private static final Flavor[] ALL_FLAVORS = {
        Flavor.UBE, Flavor.MANGO, Flavor.MACAPUNO, Flavor.PANDAN, Flavor.TABLEA,
        Flavor.MELON, Flavor.JACKFRUIT, Flavor.DURIAN, Flavor.GUYABANO};

    /** Prevents instantiation of this utility class. */
    private GameData() {
    }

    /**
     * Fills a world with its home, factories and houses.
     *
     * <p><b>Pre-condition:</b> the world is empty.<br>
     * <b>Post-condition:</b> the home, 10 factories and 16 houses are placed.</p>
     *
     * @param world  the world to fill
     * @param random the random generator the factories use for stocking
     */
    public static void populate(World world, Random random) {
        world.setHome(new PlayerHome());
        addFactories(world, random);
        addHouses(world);
    }

    /**
     * Builds every combination of the given candy types and flavors.
     *
     * @param types   the candy types
     * @param flavors the flavors each type is made in
     * @return the list of candies, type by type
     */
    private static List<Candy> mix(CandyType[] types, Flavor... flavors) {
        List<Candy> result = new ArrayList<>();
        for (CandyType t : types) {
            for (Flavor f : flavors) {
                result.add(new Candy(t, f));
            }
        }
        return result;
    }

    /**
     * Builds the list of candies of one flavored type in several flavors.
     *
     * @param type    the candy type
     * @param flavors the flavors
     * @return the list of candies
     */
    private static List<Candy> mix(CandyType type, Flavor... flavors) {
        return mix(new CandyType[] {type}, flavors);
    }

    /**
     * Joins several lists of candies into one.
     *
     * @param lists the lists to join
     * @return the combined list
     */
    @SafeVarargs
    private static List<Candy> join(List<Candy>... lists) {
        List<Candy> result = new ArrayList<>();
        for (List<Candy> l : lists) {
            result.addAll(l);
        }
        return result;
    }

    /**
     * Adds a factory using the final (15x15) row and column given in Appendix C.
     *
     * @param w        the world
     * @param r        the random generator the factory uses for stocking
     * @param number   the factory number
     * @param row      the row in the final 15x15 world (0 is the top row)
     * @param column   the column in the final 15x15 world (0 is the leftmost column)
     * @param produced the candies the factory can generate
     */
    private static void factory(World w, Random r, int number, int row, int column, List<Candy> produced) {
        w.addFactory(new Factory("Factory " + number, column - World.MAX_RADIUS, World.MAX_RADIUS - row, r, produced));
    }

    /**
     * Places the 10 factories of Appendix C. Each one appears when its tile is unlocked.
     *
     * @param w the world
     * @param r the random generator used for stocking
     */
    private static void addFactories(World w, Random r) {
        Flavor[] ubeToPandan = {Flavor.UBE, Flavor.MANGO, Flavor.MACAPUNO, Flavor.PANDAN};
        Flavor[] withCorn = {Flavor.UBE, Flavor.MANGO, Flavor.MACAPUNO, Flavor.PANDAN, Flavor.CANDY_CORN};
        Flavor[] tableaMelon = {Flavor.TABLEA, Flavor.MELON};
        Flavor[] tropical = {Flavor.JACKFRUIT, Flavor.DURIAN, Flavor.GUYABANO};

        // Factory 1 (introduced at 0-star): Candy Corn and Lollipop (Ube, Mango, Macapuno, Pandan)
        factory(w, r, 1, 4, 10, join(List.of(Candy.plain(CandyType.CANDY_CORN)), mix(LOLLIPOP, ubeToPandan)));
        // Factory 2 (0-star): Gummy and Marshmallow (Ube, Mango, Macapuno, Pandan, Candy Corn)
        factory(w, r, 2, 10, 4, mix(new CandyType[] {GUMMY, MARSHMALLOW}, withCorn));
        // Factory 3 (1-star): Pastillas and Yema (with Candy Corn flavor), Polvoron (Ube to Pandan)
        factory(w, r, 3, 3, 3, join(mix(new CandyType[] {PASTILLAS, YEMA}, withCorn), mix(POLVORON, ubeToPandan)));
        // Factory 4 (2-star): Gummy, Lollipop, Marshmallow, Pastillas, Yema, Polvoron in Tablea and Melon
        factory(w, r, 4, 12, 12, mix(new CandyType[] {GUMMY, LOLLIPOP, MARSHMALLOW, PASTILLAS, YEMA, POLVORON}, tableaMelon));
        // Factory 5 (3-star): Gummy, Lollipop, Marshmallow in Jackfruit, Durian and Guyabano
        factory(w, r, 5, 1, 11, mix(new CandyType[] {GUMMY, LOLLIPOP, MARSHMALLOW}, tropical));
        // Factory 6 (3-star): Lollipop in all flavors
        factory(w, r, 6, 13, 7, mix(LOLLIPOP, ALL_FLAVORS));
        // Factory 7 (3-star): Gummy in all flavors
        factory(w, r, 7, 6, 13, mix(GUMMY, ALL_FLAVORS));
        // Factory 8 (3-star): Marshmallow in all flavors
        factory(w, r, 8, 7, 1, mix(MARSHMALLOW, ALL_FLAVORS));
        // Factory 9 (4-star): Candy Corn, Candy Cane, and Pastillas/Yema/Polvoron in Ube, Mango and Melon
        factory(w, r, 9, 0, 0, join(List.of(Candy.plain(CandyType.CANDY_CORN), Candy.plain(CandyType.CANDY_CANE)),
                mix(new CandyType[] {PASTILLAS, YEMA, POLVORON}, Flavor.UBE, Flavor.MANGO, Flavor.MELON)));
        // Factory 10 (4-star): Pastillas, Yema, Polvoron in Macapuno, Pandan, Jackfruit, Durian, Guyabano
        factory(w, r, 10, 14, 2, mix(new CandyType[] {PASTILLAS, YEMA, POLVORON},
                Flavor.MACAPUNO, Flavor.PANDAN, Flavor.JACKFRUIT, Flavor.DURIAN, Flavor.GUYABANO));
    }

    /**
     * Adds a house using the final (15x15) row and column given in Appendix D.
     *
     * @param w      the world
     * @param letter the house letter
     * @param row    the row in the final 15x15 world (0 is the top row)
     * @param column the column in the final 15x15 world (0 is the leftmost column)
     * @param order  the order of the house
     */
    private static void house(World w, String letter, int row, int column, Order order) {
        w.addHouse(new House("House " + letter, column - World.MAX_RADIUS, World.MAX_RADIUS - row, order));
    }

    /**
     * Places the 16 houses of Appendix D. Each one appears when its tile is unlocked.
     *
     * <p>Appendix D lists House E's final location as Row 11, Column 9, which is House D's tile. House E's
     * introduction location (Row 0, Column 6 in the 11x11 world) corresponds to Row 2, Column 8 in the
     * 15x15 world, which is used here.</p>
     *
     * @param w the world
     */
    private static void addHouses(World w) {
        Candy corn = Candy.plain(CandyType.CANDY_CORN);
        Candy cane = Candy.plain(CandyType.CANDY_CANE);

        house(w, "A", 5, 5, new Order(100).addItem(corn, 4).addAnyFlavor(GUMMY, 2)
                .addAnyFlavor(LOLLIPOP, 2).addAnyFlavor(MARSHMALLOW, 2));
        house(w, "B", 9, 6, new Order(150).addItem(corn, 15));
        house(w, "C", 7, 10, new Order(250).addAnyFlavor(GUMMY, 5).addAnyFlavor(MARSHMALLOW, 5)
                .addAnyFlavor(PASTILLAS, 5).addAnyFlavor(YEMA, 5).addAnyFlavor(POLVORON, 5));
        house(w, "D", 11, 9, new Order(400).addItem(corn, 5).addItem(cane, 5)
                .addAnyFlavor(PASTILLAS, 10).addAnyFlavor(YEMA, 10).addAnyFlavor(POLVORON, 10));
        house(w, "E", 2, 8, new Order(300).addItem(corn, 10).addAnyFlavor(YEMA, 5).addAnyFlavor(PASTILLAS, 5)
                .addItem(new Candy(LOLLIPOP, Flavor.UBE), 5).addItem(new Candy(LOLLIPOP, Flavor.MACAPUNO), 5));
        house(w, "F", 12, 3, new Order(300).addItem(new Candy(GUMMY, Flavor.TABLEA), 7)
                .addItem(new Candy(MARSHMALLOW, Flavor.TABLEA), 7).addItem(new Candy(PASTILLAS, Flavor.TABLEA), 8)
                .addItem(new Candy(POLVORON, Flavor.TABLEA), 8));
        house(w, "G", 6, 2, new Order(400).addAnyFlavor(PASTILLAS, 20)
                .addItem(new Candy(PASTILLAS, Flavor.DURIAN), 10).addItem(new Candy(PASTILLAS, Flavor.JACKFRUIT), 10));
        house(w, "H", 8, 12, new Order(300).addAnyFlavor(POLVORON, 10).addAnyFlavor(YEMA, 5)
                .addAnyFlavor(PASTILLAS, 5).addItem(new Candy(GUMMY, Flavor.MANGO), 5)
                .addItem(new Candy(MARSHMALLOW, Flavor.PANDAN), 5));
        house(w, "I", 1, 4, new Order(450).addItem(new Candy(LOLLIPOP, Flavor.JACKFRUIT), 9)
                .addItem(new Candy(LOLLIPOP, Flavor.DURIAN), 9).addItem(new Candy(LOLLIPOP, Flavor.PANDAN), 9)
                .addItem(new Candy(LOLLIPOP, Flavor.UBE), 9).addItem(new Candy(LOLLIPOP, Flavor.MACAPUNO), 9));
        house(w, "J", 4, 1, new Order(350).addItem(corn, 5).addItem(new Candy(MARSHMALLOW, Flavor.MANGO), 6)
                .addItem(new Candy(YEMA, Flavor.MANGO), 7).addItem(new Candy(PASTILLAS, Flavor.MANGO), 8)
                .addItem(new Candy(GUMMY, Flavor.MANGO), 9));
        house(w, "K", 10, 1, new Order(400).addItem(new Candy(GUMMY, Flavor.UBE), 10)
                .addItem(new Candy(GUMMY, Flavor.MANGO), 10).addItem(new Candy(GUMMY, Flavor.MACAPUNO), 10)
                .addItem(new Candy(GUMMY, Flavor.PANDAN), 10));
        house(w, "L", 13, 6, new Order(300).addItem(new Candy(PASTILLAS, Flavor.UBE), 10)
                .addItem(new Candy(YEMA, Flavor.UBE), 10).addItem(new Candy(POLVORON, Flavor.UBE), 10));
        house(w, "M", 13, 13, new Order(300).addItem(new Candy(PASTILLAS, Flavor.PANDAN), 10)
                .addItem(new Candy(YEMA, Flavor.PANDAN), 10).addItem(new Candy(POLVORON, Flavor.PANDAN), 10));
        house(w, "N", 3, 14, new Order(250).addItem(cane, 16).addItem(new Candy(POLVORON, Flavor.JACKFRUIT), 3)
                .addItem(new Candy(POLVORON, Flavor.DURIAN), 3).addItem(new Candy(LOLLIPOP, Flavor.TABLEA), 3));
        house(w, "O", 14, 0, new Order(1000).addItem(cane, 100).addItem(corn, 10));
        house(w, "P", 14, 10, new Order(250).addItem(corn, 5).addItem(cane, 5)
                .addItem(new Candy(PASTILLAS, Flavor.MACAPUNO), 5).addItem(new Candy(YEMA, Flavor.MACAPUNO), 5)
                .addItem(new Candy(POLVORON, Flavor.MACAPUNO), 5));
    }
}
