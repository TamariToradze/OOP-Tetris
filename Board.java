// Board.java

import java.util.Arrays;

/**
 CS108 Tetris Board.
 Represents a Tetris board -- essentially a 2-d grid
 of booleans. Supports tetris pieces and row clearing.
 Has an "undo" feature that allows clients to add and remove pieces efficiently.
 Does not do any drawing or have any idea of pixels. Instead,
 just represents the abstract 2-d board.
*/
	public class Board {
		// Some ivars are stubbed out for you:
		private int width;
		private int height;
		private boolean[][] grid;
		private boolean DEBUG = true;
		boolean committed;

		private int[] widths;
		private int[] heights;

		private int[] tmpWidths;
		private int[] tmpHeights;
		private boolean[][] cpyGrid;
		private int  newMaxH;  // new max Height
		private int oldMaxH;    // old max Height


		// Here a few trivial methods are provided:

		/**
		 * Creates an empty board of the given width and height measured in blocks.
		 */
		public Board(int width, int height) {
			this.width = width;
			this.height = height;
			grid = new boolean[width][height];
			committed = true;
			widths = new int[height];
			heights = new int[width];
			newMaxH=0;
			tmpWidths= new int[height];
			tmpHeights=new int[width];
			cpyGrid=new boolean[width][height];

			Arrays.fill(heights, 0);
			Arrays.fill(widths, 0);
            commit();
		}

		/**
		 * Returns the width of the board in blocks.
		 */
		public int getWidth() {
			return width;
		}

		/**
		 * Returns the height of the board in blocks.
		 */
		public int getHeight() {
			return height;
		}

		/**
		 * Returns the max column height present in the board. For an empty board
		 * this is 0.
		 */
		public int getMaxHeight() {
			return newMaxH;
		}

		/**
		 * Checks the board for internal consistency -- used for debugging.
		 */
		public void sanityCheck() {
			if (DEBUG) {
				int[] filledH = new int[width];
				int[] filledW = new int[height];
				int maxH= 0;
				for(int i = 0; i < width; i++)
					for(int j = 0; j < height; j++)
						if(grid[i][j]){
							filledW[j]++;
							filledH[i] = Math.max(filledH[i], j+1);
							maxH= Math.max(filledH[i], maxH);
						}
			 asserts(filledH,filledW,maxH);
			}

			}
			private void asserts(int[] filledH, int[] filledW,int maxH) {
				assert (maxH == newMaxH);
				assert (Arrays.equals(filledW,widths));
				assert(Arrays.equals(filledH,heights));
			}




		/**
		 * Given a piece and an x, returns the y value where the piece would come to
		 * rest if it were dropped straight down at that x.
		 *
		 * <p>
		 * Implementation: use the skirt and the col heights to compute this fast --
		 * O(skirt length).
		 */
		public int dropHeight(Piece piece, int x) {
			if (x >= height|| x < 0 )
				return -1;
			int ans = 0;
			int[] skirt = piece.getSkirt();
            int w=piece.getWidth();
			for (int i = 0; i < w; i++) {
				int diff = getColumnHeight(x + i) - skirt[i];
				if (diff > ans)
					ans = diff;
			}
			return ans;
		}

		/**
		 * Returns the height of the given column -- i.e. the y value of the highest
		 * block + 1. The height is 0 if the column contains no blocks.
		 */
		public int getColumnHeight(int x) {
			if (!(x < 0 || x >= width))
				return heights[x];
				return -1;

		}
		/**
		 * Returns the number of filled blocks in the given row.
		 */
		public int getRowWidth(int y) {
			if (!(y < 0 || y >= height))
				return widths[y];
				return -1;

		}

		/**
		 * Returns true if the given block is filled in the board. Blocks outside of
		 * the valid width/height area always return true.
		 */
		public boolean getGrid(int x, int y) {
			if (x < width && x>=0 && y <height && y >=0)
				return grid[x][y];
				return true;

		}

		public static final int PLACE_OK = 0;
		public static final int PLACE_ROW_FILLED = 1;
		public static final int PLACE_OUT_BOUNDS = 2;
		public static final int PLACE_BAD = 3;

		/**
		 * Attempts to add the body of a piece to the board. Copies the piece blocks
		 * into the board grid. Returns PLACE_OK for a regular placement, or
		 * PLACE_ROW_FILLED for a regular placement that causes at least one row to
		 * be filled.
		 *
		 * <p>
		 * Error cases: A placement may fail in two ways. First, if part of the
		 * piece may falls out of bounds of the board, PLACE_OUT_BOUNDS is returned.
		 * Or the placement may collide with existing blocks in the grid in which
		 * case PLACE_BAD is returned. In both error cases, the board may be left in
		 * an invalid state. The client can use undo(), to recover the valid,
		 * pre-place state.
		 */
		public int place(Piece piece, int x, int y) {
			if (!committed) throw new RuntimeException("place commit problem");
			int res = PLACE_OK;
			committed = false;
			commitRes();
			if(checkBounds(x,y,piece)) {
				return PLACE_OUT_BOUNDS;
			}

			res=findRes(piece, x, y, res);
			sanityCheck();
			return res;
		}

		private boolean checkBounds(int x, int y, Piece piece){
		return (x + piece.getWidth() < 0 || x + piece.getWidth() > width || y + piece.getHeight() < 0 || y + piece.getHeight() > height);
		}

		private int findRes(Piece piece, int x, int y, int res){
			for(TPoint point : piece.getBody()) {
				int newX = point.x + x;
				int newY = point.y + y;

				if(newX < 0 || newX >= width || newY < 0 || newY >= height) {
					return PLACE_OUT_BOUNDS;
				}

				if (grid[newX][newY]) {return PLACE_BAD;}

				grid[newX][newY] = true;

				widths[newY]++;
				heights[newX] = Math.max(heights[newX], newY + 1);

				newMaxH= Math.max(newMaxH, heights[newX]);
				if (widths[newY] == width) {res = PLACE_ROW_FILLED;}
			}
			return res;
		}

		/**
		 * Deletes rows that are filled all the way across, moving things above
		 * down. Returns the number of rows cleared.
		 */
		public int clearRows() {
			int rowsCleared = 0;
			int des = 0;
			committed = false;
			commitRes();
			for(int i = 0; i < height; i++) {
				if(widths[i] == width){
					rowsCleared++;
					continue;
				}
				if(rowsCleared > 0)
					forRow(des, i);
				des++;
			}

			for (; des < height; des++) {
				widths[des] = 0;
				forCol(des);
				newMaxH--;
			}

			sanityCheck();
			return rowsCleared;
		}


		/**
		 * Reverts the board to its state before up to one place and one
		 * clearRows(); If the conditions for undo() are not met, such as calling
		 * undo() twice in a row, then the second undo() does nothing. See the
		 * overview docs.
		 */
		public void undo() {
			if (!committed) {
				committed = true;
				boolean[][] tmp = grid;
				grid = cpyGrid;
				cpyGrid = tmp;
				forHeights();
				forWidths();
				newMaxH = oldMaxH;
		}
			sanityCheck();

		}
		private void forHeights(){
			int[] tmp = heights;
			heights = tmpHeights;
			tmpHeights= tmp;
		}
		private void forWidths(){
			int[] tmp = widths;
			widths = tmpWidths;
			tmpWidths = tmp;
		}

		/**
		 * Puts the board in the committed state.
		 */
		public void commit() {
			committed = true;

		}

		/*
		 * Renders the board state as a big String, suitable for printing. This is
		 * the sort of print-obj-state utility that can help see complex state
		 * change over time. (provided debugging utility)
		 */
		public String toString() {
			StringBuilder buff = new StringBuilder();
			for (int y = height - 1; y >= 0; y--) {
				buff.append('|');
				for (int x = 0; x < width; x++) {
					if (getGrid(x, y))
						buff.append('+');
					else
						buff.append(' ');
				}
				buff.append("|\n");
			}
			for (int x = 0; x < width + 2; x++)
				buff.append('-');
			return (buff.toString());
		}

private void commitRes(){
	//for grid
	for(int i = 0; i < width; i++) {
		System.arraycopy(grid[i], 0, cpyGrid[i], 0, height);
	}
	//for heights
	System.arraycopy(heights, 0, tmpHeights, 0, width);
	//for widths
	System.arraycopy(widths, 0, tmpWidths, 0, height);

	oldMaxH= newMaxH;
}

private void forRow(int des, int i){
	widths[des] = widths[i];
	for(int j = 0; j < width;j++)
		grid[j][des] = grid[j][i];

}
	private void forCol(int des){
		for(int i = 0; i < width; i++){
			grid[i][des] = false;
			heights[i]--;
		}
	}

}

