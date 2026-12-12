package tree;

import java.nio.ByteBuffer;

public class Node implements Comparable<Node> {
    long freq;
    private ByteBuffer symbol;
    Node left, right;

    // leaf constructor
    public Node(ByteBuffer symbol, long freq) {
        this.symbol = symbol;
        this.freq = freq;
        this.left = null;
        this.right = null;
    }

    // internal constructor
    public Node (Node left, Node right) {
        this.symbol = null;
        this.freq = left.freq + right.freq;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public ByteBuffer getSymbol() {
        return symbol;
    }
    public long getFreq() {
        return freq;
    }
    public Node getLeft() {
        return left;
    }
    public Node getRight() {
        return right;
    }

    @Override
    public int compareTo(Node other){
        return Long.compare(this.freq, other.freq);
    }
}
