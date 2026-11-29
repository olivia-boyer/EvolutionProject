import java.util.Random;

//idk what the fuck is going on with this or why it won't compile
public class Farm implements Comparable<Farm>{
      public static final int WIDTH = 73;
      public static final int HEIGHT = 53;

      public final int EMPTY = 0;
      public final int UNPLANTABLE = -1;
      public final int POND = -2;

      private final int[][] BASE_MAP = createBaseMap();
      public double probability; //used in evolution script
      public int[][] layout;

      public Farm() {
        this.layout = new int[HEIGHT][WIDTH];
        for (int r = 0; r < HEIGHT; r++) {
          System.arraycopy(BASE_MAP[r], 0, this.layout[r], 0, WIDTH);
        }
      }

      private static int[][] createBaseMap() {
        int[][] map = new int[HEIGHT][WIDTH];

        // each row is {x1, x2, y1, y2}
        int[][] blocked = {
          // greenhouse
          {22, 32, 2, 9}, {22, 30, 10, 11},
          // left edge
          {1, 4, 15, 26}, {1, 3, 27, 27}, {1, 2, 28, 28}, {1, 1, 29, 29},
          // house
          {56, 73, 1, 7}, {70, 73, 8, 9}, {56, 68, 8, 8}, {56, 67, 9, 9},
          {55, 55, 1, 5}, {54, 54, 1, 4}, {53, 53, 1, 3}, {52, 52, 1, 1},
          // small pond
          {48,52,20,24}, {21-24,52,52}, {25,25,49,52},
          //large pond
          {41,41,34,40}, {42,42,33,41}, {43,43,32,43}, {44,46,31,44}, {47,47,32,44},
          {48,48,32,43}, {49,49,34,42}, {50,50,35,39}
          
        };
        //fill in with zeros
        //add in the -2's
        //add in the -1's

      }

    }

    public void randomize() {
      Random rand = new Random();
      for (int i = 0; i < this.WIDTH; i++) {
        for (int j = 0; j < this.HEIGHT; j++) {
          if (this.layout[i][j] >= 0) {
            this.layout[i][j] = rand.nextInt(0,24);
          }
        }
      }
    }

        //returns array of squares covered by scarecrows
    //true => protected
    //false => not protected
    public boolean[][] scarecrows() {
      return null;
    }

    //returns array of squares covered by sprinklers
    //true => watered
    //false => not watered
    public boolean[][] sprinklers() {
      return null;
    }

    //returns fitness score of the farm
    public double getFitness() {
        return 0.0;
    }


    public int compareTo(Farm other) {
      return (int) (this.getFitness() - other.getFitness());
    }

