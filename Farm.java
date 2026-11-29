import java.util.Random;

//idk what the fuck is going on with this or why it won't compile
public class Farm implements Comparable<Farm> {
  public static final int WIDTH = 73;
  public static final int HEIGHT = 53;

  public static final int EMPTY = 0;
  public static final int UNPLANTABLE = -1;
  public static final int POND = -2;

  private static final int[][] BASE_MAP = createBaseMap();
  public double probability; // used in evolution script
  public int[][] layout;

  public Farm() {
    this.layout = new int[WIDTH][HEIGHT];
    for (int r = 0; r < WIDTH; r++) {
      System.arraycopy(BASE_MAP[r], 0, this.layout[r], 0, HEIGHT);
    }
  }

  // util for avoiding array out of bounds issues
  private static int clamp(int min, int max, int input) {
    if (input < min) {
      return min;
    }
    if (input > max) {
      return max;
    }
    return input;
  }

  private static int[][] createBaseMap() {
    int[][] map = new int[WIDTH][HEIGHT];

    // each row is {x1, x2, y1, y2}
    int[][] blocked = {
        // greenhouse
        { 22, 32, 2, 9 }, { 22, 30, 10, 11 },
        // left edge
        { 1, 4, 15, 26 }, { 1, 3, 27, 27 }, { 1, 2, 28, 28 }, { 1, 1, 29, 29 },
        // house
        { 56, 73, 1, 7 }, { 70, 73, 8, 9 }, { 56, 68, 8, 8 }, { 56, 67, 9, 9 },
        { 55, 55, 1, 5 }, { 54, 54, 1, 4 }, { 53, 53, 1, 3 }, { 52, 52, 1, 1 },
        // idx 0-13 are -1
        // rest are -2
        // small pond
        { 48, 52, 20, 24 }, { 21, 24, 52, 52 }, { 25, 25, 49, 52 },
        // large pond
        { 41, 41, 34, 40 }, { 42, 42, 33, 41 }, { 43, 43, 32, 43 }, { 44, 46, 31, 44 }, { 47, 47, 32, 44 },
        { 48, 48, 32, 43 }, { 49, 49, 34, 42 }, { 50, 50, 35, 39 }

    };

    // add in -1's
    for (int b = 0; b <= 13; b++) {
      for (int i = blocked[b][0]; i < blocked[b][1]; i++) {
        for (int j = blocked[b][2]; j < blocked[b][3]; j++) {
          map[i][j] = UNPLANTABLE;
        }
      }
    }

    // add in the -2's
    for (int b = 14; b < blocked.length; b++) {
      for (int i = blocked[b][0]; i < blocked[b][1]; i++) {
        for (int j = blocked[b][2]; j < blocked[b][3]; j++) {
          map[i][j] = POND;
        }
      }
    }
    return map;
  }

  public void randomize() {
    Random rand = new Random();
    for (int i = 0; i < WIDTH; i++) {
      for (int j = 0; j < HEIGHT; j++) {
        if (this.layout[i][j] >= 0) {
          this.layout[i][j] = rand.nextInt(23);
        }
      }
    }
  }

  // returns array of squares covered by scarecrows
  // true => protected
  // false => not protected
  public boolean[][] scarecrows() {
    boolean[][] scaremap = new boolean[WIDTH][HEIGHT];

      for (int i = 0; i < WIDTH; i++) {
        for (int j = 0; j < HEIGHT; j++) {
          if (this.layout[i][j] == 22) {
            //fill in corresponding areas with true
            //fill in 13x13 square
            for (int k = clamp(0, WIDTH - 1, i - 6); k <= clamp(0, WIDTH - 1, i + 6); k++) {
              for (int l = clamp(0, HEIGHT - 1, j - 6); l <= clamp(0, HEIGHT - 1, j + 6); l++) {
                scaremap[k][l] = true;
              }
            }

            // top and bottom outsides
            for (int k = clamp(0, WIDTH - 1, i - 5); k <= clamp(0, WIDTH - 1, i + 5); k++) {
              scaremap[k][clamp(0, HEIGHT - 1, j - 8)] = true;
              scaremap[k][clamp(0, HEIGHT - 1, j - 7)] = true;
              scaremap[k][clamp(0, HEIGHT - 1, j + 7)] = true;
              scaremap[k][clamp(0, HEIGHT - 1, j + 8)] = true;
            }

            // left and right outsides
            for (int l = clamp(0, HEIGHT - 1, j - 5); l <= clamp(0, HEIGHT - 1, j + 5); l++) {
              scaremap[clamp(0, WIDTH - 1, i - 8)][l] = true;
              scaremap[clamp(0, WIDTH - 1, i - 7)][l] = true;
              scaremap[clamp(0, WIDTH - 1, i + 7)][l] = true;
              scaremap[clamp(0, WIDTH - 1, i + 8)][l] = true;
            }

          }
        }
      }

      return scaremap;
    }

    // returns array of squares covered by sprinklers
    // true => watered
    // false => not watered
    public boolean[][] sprinklers() {
      boolean[][] watermap = new boolean[WIDTH][HEIGHT];

      for (int i = 0; i < WIDTH; i++) {
        for (int j = 0; j < HEIGHT; j++) {

          //basic sprinkler
          if (this.layout[i][j] == 19) {
            watermap[i][j] = true;
            watermap[clamp(0, WIDTH - 1, i - 1)][j] = true;
            watermap[clamp(0, WIDTH - 1, i + 1)][j] = true;
            watermap[i][clamp(0, HEIGHT - 1, j - 1)] = true;
            watermap[i][clamp(0, HEIGHT - 1, j + 1)] = true;
          }

          //quality sprinkler
          if (this.layout[i][j] == 20) {

            for (int k = clamp(0, WIDTH - 1, i - 1); k <= clamp(0, WIDTH - 1, i + 1); k++) {
              for (int l = clamp(0, HEIGHT - 1, j - 1); l <= clamp(0, HEIGHT - 1, j + 1); l++) {
                watermap[k][l] = true;
              }
            }
          }

          //iridium sprinkler
          if (this.layout[i][j] == 21) {
            for (int k = clamp(0, WIDTH - 1, i - 2); k <= clamp(0, WIDTH - 1, i + 2); k++) {
              for (int l = clamp(0, HEIGHT - 1, j - 2); l <= clamp(0, HEIGHT - 1, j + 2); l++) {
                watermap[k][l] = true;
              }
            }
          }
        }
      }

      return watermap;
    }

    // returns fitness score of the farm
    public double getFitness() {
      boolean[][] watered = sprinklers();
      boolean[][] protectedByScarecrow = scarecrows();

      double totalRevenue = 0.0;
      double totalExpenses = 0.0;
      int freeSquares = 0;

      for (int i = 0; i < WIDTH; i++) {
        for (int j = 0; j < HEIGHT; j++) {
          int id = this.layout[i][j];
          if (id < 0) continue; // unplantable or pond

          if (id == EMPTY) {
            freeSquares++;
            continue;
          }
          Item item = Evolution.itemList[id];
          totalExpenses += item.getExpense();

          if (item.type == Item.Type.CROP) {
            double cropRev = item.getRevenue();

            // -15% revenue if outside scarecrow radius
            if (!protectedByScarecrow[i][j]) {
              cropRev *= 0.85;
            }

            // hand watering penalty (-3g/day * 28 days = -84g) if not covered by sprinkler
            if (!watered[i][j]) {
              totalExpenses += 3.0 * item.season;
            }

            totalRevenue += cropRev;
          }
        }
      }

      return totalRevenue - totalExpenses + (0.1 * freeSquares);
    }

    @Override
    public int compareTo(Farm other) {
      return Double.compare(this.getFitness(), other.getFitness());
    }
  }
