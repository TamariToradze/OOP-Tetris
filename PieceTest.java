
import static org.junit.Assert.*;
import java.util.*;

import org.junit.*;

/*
  Unit test for Piece class -- starter shell.
 */
public class PieceTest {
	// You can create data to be used in the your
	// test cases like this. For each run of a test method,
	// a new PieceTest object is created and setUp() is called
	// automatically by JUnit.
	// For example, the code below sets up some
	// pyramid and s pieces in instance variables
	// that can be used in tests.
	private Piece pyr1, pyr2, pyr3, pyr4;
	private Piece lOrigin, lRight, lUpsideDown, lLeft;
	private Piece s, sRotated;
	private Piece[] pieces;

	@Before
	public void setUp() throws Exception {

		pyr1 = new Piece(Piece.PYRAMID_STR);
		pyr2 = pyr1.computeNextRotation();
		pyr3 = pyr2.computeNextRotation();
		pyr4 = pyr3.computeNextRotation();

		lOrigin = new Piece(Piece.L1_STR);
		lRight = lOrigin.computeNextRotation();
		lUpsideDown = lRight.computeNextRotation();
		lLeft = lUpsideDown.computeNextRotation();

		s = new Piece(Piece.S1_STR);
		sRotated = s.computeNextRotation();
		pieces = Piece.getPieces();
	}

	// Here are some sample tests to get you started

	@Test
	public void testSampleSize() {
		// Check size of pyr piece
		assertEquals(3, pyr1.getWidth());
		assertEquals(2, pyr1.getHeight());
		assertEquals(2, pyr2.getWidth());
		assertEquals(3, pyr2.getHeight());

		assertEquals(3, pyr3.getWidth());
		assertEquals(2, pyr3.getHeight());

		assertEquals(2, pyr4.getWidth());
		assertEquals(3, pyr4.getHeight());

		// Now try with some other piece, made a different way
		Piece l = new Piece(Piece.STICK_STR);
		assertEquals(1, l.getWidth());
		assertEquals(4, l.getHeight());


	}
	@Test
	public void testSampleSize2(){
		assertEquals(2, sRotated.getWidth());
		assertEquals(3, s.getWidth());

		assertEquals(3, sRotated.getHeight());
		assertEquals(2, s.getHeight());
	}

	@Test
	public void testRotation(){
		assertEquals(2, lOrigin.getWidth());
		assertEquals(3, lOrigin.getHeight());
		assertEquals(3, lRight.getWidth());
		assertEquals(2, lRight.getHeight());
		assertEquals(2, lUpsideDown.getWidth());
		assertEquals(3, lUpsideDown.getHeight());
		assertEquals(3, lLeft.getWidth());
		assertEquals(2, lLeft.getHeight());

	}
   @Test
   public void testPyrSkirt(){
	   assertTrue(Arrays.equals(new int[] {0, 0, 0}, pyr1.getSkirt()));
	   assertTrue(Arrays.equals(new int[] {1, 0}, pyr2.getSkirt()));
	   assertTrue(Arrays.equals(new int[] {1, 0, 1}, pyr3.getSkirt()));
	   assertTrue(Arrays.equals(new int[] {0, 1}, pyr4.getSkirt()));
   }

	@Test
	public void testRotSkirt() {
		assertTrue(Arrays.equals(new int[] {0, 0}, lOrigin.getSkirt()));
		assertTrue(Arrays.equals(new int[] {0, 1, 1}, lLeft.getSkirt()));
		assertTrue(Arrays.equals(new int[] {0, 0, 0}, lRight.getSkirt()));
		assertTrue(Arrays.equals(new int[] {2, 0}, lUpsideDown.getSkirt()));
		assertTrue(Arrays.equals(new int[] {1, 0}, sRotated.getSkirt()));
		assertTrue(Arrays.equals(new int[] {0, 0, 1}, s.getSkirt()));
	}
	@Test
	public void testStickRot(){
		assertFalse(pieces[0].fastRotation().equals(pieces[0]));
		assertEquals(pieces[0].fastRotation().fastRotation(),pieces[0]);
	}

	@Test
	public void testlOriginRot(){
		assertFalse(pieces[1].equals(pieces[1].fastRotation().fastRotation().fastRotation()));
		assertEquals(pieces[1].fastRotation().fastRotation().fastRotation().fastRotation(),pieces[1]);
	}

	@Test
	public void testlRight(){
		assertFalse(pieces[2].equals(pieces[2].fastRotation().fastRotation().fastRotation()));
		assertTrue(pieces[2].fastRotation().fastRotation().fastRotation().fastRotation().equals(pieces[2]));

	}

	@Test
	public void testS1Rot(){
		assertFalse(pieces[3].equals(pieces[3].fastRotation()));
		assertEquals(pieces[3].fastRotation().fastRotation(), pieces[3]);
	}
	@Test
	public void testS2Rot(){
		assertFalse(pieces[4].equals(pieces[4].fastRotation()));
		assertEquals(pieces[4].fastRotation().fastRotation(),pieces[4]);
	}

	@Test
	public void testSquareRot(){
		assertEquals(pieces[5].fastRotation(),pieces[5]);
		assertTrue(pieces[5].equals(pieces[5].fastRotation().fastRotation()));

	}
	@Test
	public void testPyrRot(){
		assertFalse(pieces[6].equals(pieces[6].fastRotation()));
		assertFalse(pieces[6].equals(pieces[6].fastRotation().fastRotation()));
		assertEquals(pieces[6].fastRotation().fastRotation().fastRotation().fastRotation(),pieces[6]);
	}


}