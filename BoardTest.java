import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

import org.junit.*;

public class BoardTest {
	Board b;
	Piece pyr1, pyr2, pyr3, pyr4, s, sRotated, k;
	Piece currentLShape;

	// This shows how to build things in setUp() to re-use
	// across tests.

	// In this case, setUp() makes shapes,
	// and also a 3X6 board, with pyr placed at the bottom,
	// ready to be used by tests.
	@Before
	public void setUp() throws Exception {
		b = new Board(3, 6);

		pyr1 = new Piece(Piece.PYRAMID_STR);
		pyr2 = pyr1.computeNextRotation();
		pyr3 = pyr2.computeNextRotation();
		pyr4 = pyr3.computeNextRotation();

		s = new Piece(Piece.S1_STR);
		sRotated = s.computeNextRotation();
		k = new Piece(Piece.STICK_STR);

		b.place(pyr1, 0, 0);
	}

	// Check the basic width/height/max after the one placement
	@Test
	public void testSample1() {
		assertEquals(1, b.getColumnHeight(0));
		assertEquals(2, b.getColumnHeight(1));
		assertEquals(2, b.getMaxHeight());
		assertEquals(3, b.getRowWidth(0));
		assertEquals(1, b.getRowWidth(1));
		assertEquals(0, b.getRowWidth(2));
	}

	// Place sRotated into the board, then check some measures
	@Test
	public void testSample2() {
		b.commit();
		int result = b.place(sRotated, 1, 1);
		assertEquals(Board.PLACE_OK, result);
		assertEquals(1, b.getColumnHeight(0));
		assertEquals(4, b.getColumnHeight(1));
		assertEquals(3, b.getColumnHeight(2));
		assertEquals(4, b.getMaxHeight());
	}


	@Test
	public void testRowClearingBehavior() {
		b.clearRows();
		assertEquals("Expected column 0 to be empty", 0, b.getColumnHeight(0));
		assertEquals("Expected column 1 to have one block", 1, b.getColumnHeight(1));
		assertEquals("Row 0 should have one block", 1, b.getRowWidth(0));
		assertEquals("Row 1 should be empty", 0, b.getRowWidth(1));
		assertEquals("Board max height should be 1", 1, b.getMaxHeight());
		b.commit();
		b.place(pyr2, 1, 0);
		b.clearRows();
		Piece[] allP= Piece.getPieces();
		Piece lShapeRotated = allP[Piece.L2].fastRotation().fastRotation();
		b.commit();
		int y = b.dropHeight(lShapeRotated, 0);
		b.place(lShapeRotated, 0, y);
		b.clearRows();
		assertEquals("No blocks should remain", 0, b.getMaxHeight());
		assertEquals("Column 1 should be cleared", 0, b.getColumnHeight(1));
		assertEquals("Row 0 should be empty", 0, b.getRowWidth(0));
	}


	@Test
	public void testDropStackingBehavior() {
		Board b = new Board(10, 10);
		int desH = 3;
		while (b.place(sRotated, 5, b.dropHeight(sRotated, 5)) != Board.PLACE_OUT_BOUNDS) {
			assertEquals("Max height mismatch after placing piece", desH, b.getMaxHeight());
			desH += 2;
			b.commit();
		}
	}



	@Test
	public void testForUndo(){
		b.undo();
		assertEquals(0, b.getMaxHeight());
		assertEquals(0, b.getColumnHeight(1));
		assertEquals(0, b.getRowWidth(0));
	}

	@Test
	public void testBoardAfterSequentialPlacements() {
		 b = new Board(3, 6);
		for (int j = 0; j < 3; j++) {
			b.commit();
			int ycoor = b.dropHeight(s, 0);
			b.place(s, 0, ycoor);
			b.clearRows();
		}

		b.commit(); // Finalize changes
		assertTrue("Column 0 should have height 5, but got " + b.getColumnHeight(0), b.getColumnHeight(0) == 5);
		assertTrue("Column 1 should be fully filled (height 6)", b.getColumnHeight(1) == 6);
		assertTrue("Overall board height mismatch", b.getHeight() == 6 && b.getMaxHeight() == 6);
		int[] w = {2, 2, 2};
		for (int r = 0; r < w.length; r++) {
			assertTrue("Row " + r + " should have width " + w[r], b.getRowWidth(r) == w[r]);
		}

		assertEquals("The board width should be exactly 3 columns", b.getWidth(), 3);
	}
	

	@Test
	public void checkUndoAfterPlacement() {
		Board b = new Board(2, 2);
		b.commit();
		b.place(pyr1, 0, 0);
		b.undo();
		assertTrue("Expected column 1 to be empty", b.getColumnHeight(1) == 0);
		assertTrue("Max height should be reset to 0 after undo", b.getMaxHeight() == 0);
		assertTrue("Row 0 should have width 0 after undo", b.getRowWidth(0) == 0);
	}


	@Test
	public void testToStringEmpty() {
		Board board = new Board(4, 4);
		String expected =
				"|    |\n"+
						"|    |\n"+
						"|    |\n"+
						"|    |\n"+
						"------";
		assertEquals(expected, board.toString());
	}



}