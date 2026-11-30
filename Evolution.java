import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
import java.util.random.*;

public class Evolution {
    public static Item[] itemList = new Item[23];
    private static Farm p1; // first parent
    private static Farm p2; // second parent
    private static Random rand;

    private static void initializeItems() {
        itemList[0] = new Item(0, "empty", null, 0, 0, 0, 0, 0);
        itemList[1] = new Item(1, "blueberry", Item.Type.CROP, 80, 50 * 3, 13, 4, 0);
        itemList[2] = new Item(2, "corn", Item.Type.CROP, 150, 50, 14, 4, 0);
        itemList[3] = new Item(3, "hops", Item.Type.CROP, 60, 25, 11, 1, 0);
        itemList[4] = new Item(4, "hot pepper", Item.Type.CROP, 40, 40, 5, 3, 0);
        itemList[5] = new Item(5, "melon", Item.Type.CROP, 80 * 4, 250, 12, 0, 0);
        itemList[6] = new Item(6, "poppy", Item.Type.CROP, 100 * 7, 140, 7, 0, 0);
        itemList[7] = new Item(7, "radish", Item.Type.CROP, 40 * 4, 90, 6, 0, 0);
        itemList[8] = new Item(8, "red cabage", Item.Type.CROP, 100 * 3, 260, 9, 0, 0);
        itemList[9] = new Item(9, "starfruit", Item.Type.CROP, 400 * 2, 750, 13, 0, 0);
        itemList[10] = new Item(10, "summer spangle", Item.Type.CROP, 50 * 4, 90, 8, 0, 0);
        itemList[11] = new Item(11, "summer squash", Item.Type.CROP, 20, 45, 6, 3, 0); // cost = sell price of seeds
        itemList[12] = new Item(12, "sunflower", Item.Type.CROP, 200, 80, 8, 8, 0); // assuming seeds granted at harvest
                                                                                    // will be enough to replant
        itemList[13] = new Item(13, "tomato", Item.Type.CROP, 50, 60, 11, 4, 0);
        itemList[14] = new Item(14, "wheat", Item.Type.CROP, 10 * 7, 25, 4, 0, 0);
        itemList[15] = new Item(15, "pineapple", Item.Type.CROP, 240, 300, 14, 7, 0); // sell price using opportunity
                                                                                      // cost of not planting seeds
        itemList[16] = new Item(16, "taro root", Item.Type.CROP, 20 * 2, 100, 10, 0, 0); // TODO: account for pond issue
        itemList[17] = new Item(17, "tea leaves", Item.Type.CROP, 50, 50, 20, 1, 0);
        itemList[18] = new Item(18, "mixed seeds", Item.Type.CROP, 30 * (0 + 0 + 4 + 7) / 4, (50 + 40 + 90 + 25) / 4,
                (14 + 6 + 4 + 5) / 4, (4 + 3 + 0 + 0) / 4, 0);// averaging values of possible crops
        itemList[19] = new Item(19, "Sprinkler", Item.Type.SPRINKLER, 180, 0, 0, 0, 4);
        itemList[20] = new Item(20, "Quality Sprinkler", Item.Type.SPRINKLER, 420, 0, 0, 0, 8);
        itemList[21] = new Item(21, "Iridium Sprinkler", Item.Type.SPRINKLER, 1750, 0, 0, 0, 24);
        itemList[22] = new Item(22, "Scarecrow", Item.Type.SCARECROW, 135, 0, 0, 0, 0);

    }

    // roullette based selection
    // assigns first choice to p1 and second to p2
    private static void roullette(ArrayList<Farm> farms) {
      Random rand = new Random();
      float choice = rand.nextFloat();

      double totalFit = 0.0;

      // assign probabilities
      for (int i = 0; i < farms.size(); i++) {
        double fit = farms.get(i).getFitness();
        //avoid issues with negative fitness --> 1
        if (fit < 0) {
          fit = 1;
        }
        totalFit += fit;
      }

      //cumulative to make selection easier
      double prev = 0;
      for (int i = 0; i < farms.size(); i++) {
          double rawFit = farms.get(i).getFitness();
          if (rawFit < 0) {
            rawFit = 1;
          }
          double fit = rawFit / totalFit;
          farms.get(i).probability = fit + prev;
          prev = farms.get(i).probability;
      }

      //find p1
      int p1Index = 0;
      for (int i = 0; i < farms.size(); i++) {
        if (farms.get(i).probability > choice) {
          p1 = farms.get(i);
          p1Index = i;
          break;
        }
      }

      // find p2
      int p2Index = p1Index;
      while (p2Index == p1Index && farms.size() > 1) {
        choice = rand.nextFloat();
        for (int i = 0; i < farms.size(); i++) {
          if (farms.get(i).probability > choice) {
            p2 = farms.get(i);
            p2Index = i;
            break;
          }
        }
      }
    }

    // theoretically done
    // rank based selection
    // assigns first choice to p1 and second to p2
    private static void rank(ArrayList<Farm> farms) {
        Random rand = new Random();
        float choice = rand.nextFloat();
        // sort options
        farms.sort(null); // theoretically should work once Farm.java is fixed

        int n = farms.size();
        double sumOfRanks = n * (n + 1) / 2.0;

        // calculate percentages
        // doing cumulative percents

        // cumulative probabilities (rank 1 at index 0 up to rank N at index N - 1)
        double prev = 0;
        for (int i = 0; i < n; i++) {
            double rankProb = (i + 1) / sumOfRanks;
            farms.get(i).probability = prev + rankProb;
            prev = farms.get(i).probability;
        }

        // to start, going to use a method that is extremely biased to the top choices.
        // mostly because it seems the easiest
        // can try other methods in testing
        // in this one, each option is half as likely as the previous
        // 1st and last are special cases so not in the loop

        // find p1
        int p1Index = 0;
        for (int i = 0; i < n; i++) {
          if (farms.get(i).probability > choice) {
            p1 = farms.get(i);
            p1Index = i;
            break;
          }
        }

        // find p2 (re-spin if it picks the same index as p1)
        int p2Index = p1Index;
        while (p2Index == p1Index && n > 1) {
          choice = rand.nextFloat();
          for (int i = 0; i < n; i++) {
            if (farms.get(i).probability > choice) {
                p2 = farms.get(i);
                p2Index = i;
                break;
            }
        }
      }
    }

    // theoretically done
    // creates offspring from p1 and p2
    // returns true on success and false on failure
    // type - determine which combination to do, run this multiple times with
    // different
    // inputs to get all the offspring
    private static boolean fusion(ArrayList<Farm> farms, int type) {
      Farm baby = new Farm();
      for (int i = 0; i < baby.WIDTH; i++) {
        for (int j = 0; j < baby.HEIGHT / 2; j++) {
          if (type == 0) {
            baby.layout[i][j] = p1.layout[i][j];
          } else {
            baby.layout[i][j] = p2.layout[i][j];
          }
        }
      }

      for (int i = 0; i < baby.WIDTH; i++) {
        for (int j = baby.HEIGHT / 2; j < baby.HEIGHT; j++) {
          if (type == 0) {
            baby.layout[i][j] = p2.layout[i][j];
          } else {
            baby.layout[i][j] = p1.layout[i][j];
          }
        }
      }

      farms.add(baby);
      return true;
    }

    // theoretically done
    // function to create mutations on new offspring
    private static void mutate(Farm farm) {
      Random rand = new Random();
      int count = rand.nextInt(0, 40); // number of mutations. maximum is a little over 1% of total area
      for (int i = 0; i < count; i++) {
        // get location to change
        int col = rand.nextInt(0, Farm.WIDTH);
        int row = rand.nextInt(0, Farm.HEIGHT);

        if (farm.layout[col][row] >= 0) { // can't change blocked off sections
          farm.layout[col][row] = rand.nextInt(0, 23); // change to random item
        }
      }
    }

    // theoretically done
    // function to do the evolution
    private static void evolve(ArrayList<Farm> farms, String selectionMode) {
      if (selectionMode.equalsIgnoreCase("rank")) {
        rank(farms);
      } else {
        roullette(farms);
      }
      fusion(farms, 0);
      fusion(farms, 1);
      int children = 2; // number of children produced in fusion
      for (int i = farms.size() - children; i < farms.size(); i++) {
        mutate(farms.get(i));
      }
    }

    public static void main(String[] args) throws java.io.IOException {
      if (args.length > 0 && (args[0].equalsIgnoreCase("--help") || args[0].equalsIgnoreCase("-h"))) {
        System.out.println("Usage: java Evolution [initialPopSize] [maxGenerations] [maxTimeMillis] [logFile] [selectionMode]");
        System.out.println();
        System.out.println("Arguments (all optional, applied in order):");
        System.out.println("  initialPopSize  Starting number of farms (default: 10)");
        System.out.println("  maxGenerations  Maximum generations before stopping (default: 1000000)");
        System.out.println("  maxTimeMillis   Timeout in milliseconds (default: 60000 = 1 min)");
        System.out.println("  logFile         Output CSV filename (default: fitness_log.csv)");
        System.out.println("  selectionMode   Parent selection method: 'roulette' or 'rank' (default: roulette)");
        System.out.println();
        System.out.println("Examples:");
        System.out.println("  java Evolution");
        System.out.println("  java Evolution 10 1000000 60000 baseline_1.csv roulette");
        System.out.println("  java Evolution 50 1000000 60000 rank_1.csv rank");
        return;
      }

      initializeItems(); // initialize the item array

      // Parameters (can be overridden by command line args)
      int initialPopSize = 10;
      if (args.length > 0) {
        initialPopSize = Integer.parseInt(args[0]);
      }

      int maxGenerations = 1000000;
      if (args.length > 1) {
        maxGenerations = Integer.parseInt(args[1]);
      }

      long maxTimeMillis = 60000L; // 1 minute timeout
      if (args.length > 2) {
        maxTimeMillis = Long.parseLong(args[2]);
      }

      String logFile = "fitness_log.csv";
      if (args.length > 3) {
        logFile = args[3];
      }

      String selectionMode = "roulette";
      if (args.length > 4) {
        selectionMode = args[4];
      }

      // Create initial population let's do like 10 (?)
      ArrayList<Farm> farms = new ArrayList<Farm>(initialPopSize);
      for (int i = 0; i < initialPopSize; i++) {
        farms.add(new Farm());
        farms.get(i).randomize();
      }

      java.io.PrintWriter out = new java.io.PrintWriter(new java.io.FileWriter(logFile));
      out.println("generation,popSize,bestFitness,meanFitness");

      long startTime = System.currentTimeMillis();
      int gen = 0;

      // loop of evolution
      while (gen < maxGenerations && (System.currentTimeMillis() - startTime) < maxTimeMillis) {
        evolve(farms, selectionMode);

        // calculate best and mean fitness for this generation
        double bestFit = farms.get(0).getFitness();
        double sumFit = 0.0;
        for (int i = 0; i < farms.size(); i++) {
          double f = farms.get(i).getFitness();
          if (f > bestFit) {
            bestFit = f;
          }
          sumFit += f;
        }
        double meanFit = sumFit / farms.size();

        out.println(gen + "," + farms.size() + "," + bestFit + "," + meanFit);
        gen++;
      }
      out.close();

      Farm best = farms.get(0);
      for (int i = 0; i < farms.size(); i++) {
        if (farms.get(i).getFitness() > best.getFitness()) {
          best = farms.get(i);
        }
      }

      System.out.println("Selection mode: " + selectionMode);
      System.out.println("Generations completed: " + gen);
      System.out.println("Initial population size: " + initialPopSize);
      System.out.println("Final population size: " + farms.size());
      System.out.println("Best fitness: " + best.getFitness());
  }
}
