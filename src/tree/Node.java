package tree;

public class Node implements Comparable<Node> {
    long freq, sym;
    Node left, right;

    // leaf constructor
    Node (long freq, long sym) {
        this.freq = freq;
        this.sym = sym;
        this.left = null;
        this.right = null;
    }

    // internal constructor
    Node (Node left, Node right) {
        this.sym = 0;
        this.freq = left.freq + right.freq;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public long getSymbol() {
        return sym;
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
