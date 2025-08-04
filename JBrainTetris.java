import javax.swing.*;
import java.awt.*;
public class JBrainTetris extends JTetris {
    private final Brain brain;
    private JCheckBox brainActive;
    private boolean used;
    private Brain.Move move;
    private JCheckBox forAnimation;
    private JSlider  adversary;
    private JLabel status;

    JBrainTetris(int pixels) {
        super(pixels);
        brain = new DefaultBrain();
    }

    @Override
    public JComponent createControlPanel() {
        JComponent panel = super.createControlPanel();

        // make a little panel, put a JSlider in it. JSlider responds to getValue()
        JPanel littlePannel = new JPanel();
        panel.add(littlePannel);
        littlePannel.add(new JLabel("Adversary:"));
        adversary = new JSlider(0, 100, 0);
        adversary.setPreferredSize(new Dimension(100, 10));
        littlePannel.add(adversary);

        //for status
        status = new JLabel("*ok*");
        panel.add(status);

        forCheckBox(panel);
        return panel;
    }
    private void forCheckBox(JComponent panel){
        brainActive = new JCheckBox("Brain");
        panel.add(brainActive);
        forAnimation = new JCheckBox("Animate Falling");
        panel.add(forAnimation);
        forAnimation.setSelected(true);
    }

    @Override
    public void tick(int verb) {
        if (brainActive.isSelected() && verb == DOWN) {
            forNotUsed();
            forMove();
        }
        super.tick(verb);
    }
    private void forNotUsed(){
        if (used)
        return ;
            used = true;
            board.undo();
            move = brain.bestMove(board, currentPiece, board.getHeight(), move);
    }
    private void forMove(){
        if(move ==null)
        return ;
            if (!move.piece.equals(currentPiece))
                super.tick(ROTATE);
            int coorX=move.x;
            int coorY= move.y;

             if (coorX > currentX)
                super.tick(RIGHT);
             else  if (coorX< currentX)
                 super.tick(LEFT);
            else if (!forAnimation.isSelected() && currentY > coorY)
                super.tick(DROP);

    }

    @Override
    public void addNewPiece() {
        used = false;
        super.addNewPiece();
    }

    @Override
    public Piece pickNextPiece() {
        boolean cond = random.nextInt(99) < adversary.getValue();
        if (cond) {
            Piece nextPiece = super.pickNextPiece();
            status.setText("*ok*");
            forNext(nextPiece);
            return nextPiece;
        }
        status.setText("*ok*");
        return super.pickNextPiece();
    }

    private void forNext(Piece nextPiece ){
        double highestMoveScore = 0;
        for (Piece i : pieces) {
            board.undo();
            Brain.Move potentialMove = brain.bestMove(board, i, board.getHeight() - TOP_SPACE, null);
            if (potentialMove != null && potentialMove.score > highestMoveScore){
                highestMoveScore = potentialMove.score;
                nextPiece = i;

            }
        }
    }
    public static void main(String[] args) {

        JBrainTetris tetris = new JBrainTetris(16);
        JFrame frame = JTetris.createFrame(tetris);
        frame.setVisible(true);
    }
}