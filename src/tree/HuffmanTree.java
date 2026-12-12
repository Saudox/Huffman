package tree;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanTree {

    private final Node root;
    private final HashMap<ByteBuffer, Code> code;


    // compressing constructor
    public HuffmanTree(HashMap<ByteBuffer, Long> freqMap) {
        this.code = new HashMap<>();
        this.root = buildTree(freqMap);
        if(root != null) {
            if(root.isLeaf()) {
                this.code.put(root.getSymbol(), new Code(0L, 1));
            }
            else{
                generateCode(root, 0L, 0);
            }
        }
    }

    // decompressing constructor
    public HuffmanTree(Node root) {
        this.root = root;
        this.code = new HashMap<>();
    }

    private Node buildTree(HashMap<ByteBuffer, Long> freqMap) {
        if(freqMap.isEmpty()) {
            return null;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<ByteBuffer, Long> entry : freqMap.entrySet()) {
            pq.add(new Node(entry.getKey(), entry.getValue()));
        }

        while (pq.size()>1) {
            Node first = pq.poll();
            Node second = pq.poll();
            Node newNode = new Node(first, second);
            pq.add(newNode);
        }
        return pq.poll();
    }

    private void generateCode(Node cur, long bits, int len) {
        if(cur.isLeaf()) {
            this.code.put(cur.getSymbol(), new Code(bits, len));
            return;
        }
        generateCode(cur.getLeft(), (bits<<1) , len+1);
        generateCode(cur.getRight(), (bits<<1)|1, len+1 );
    }

    public Node getRoot() {
        return root;
    }
    public HashMap<ByteBuffer, Code> getCode() {
        return code;
    }
}
