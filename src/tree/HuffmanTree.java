package tree;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class HuffmanTree {

    private final Node root;
    private final HashMap<Long, String> code;


    // compressing constructor
    public HuffmanTree(HashMap<Long, Long> freqMap) {
        this.code = new HashMap<>();
        this.root = buildTree(freqMap);
        if(root != null) {
            if(root.isLeaf()) {
                this.code.put(root.getSymbol(), "0");
            }
            else{
                generateCode(root, new StringBuilder());
            }
        }
    }

    // decompressing constructor
    public HuffmanTree(Node root) {
        this.root = root;
        this.code = new HashMap<>();
    }

    private Node buildTree(HashMap<Long, Long> freqMap) {
        if(freqMap.isEmpty()) {
            return null;
        }

        PriorityQueue<Node> pq = new PriorityQueue<>();
        for (Map.Entry<Long, Long> entry : freqMap.entrySet()) {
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

    private void generateCode(Node cur, StringBuilder sb) {
        if(cur.isLeaf()) {
            this.code.put(cur.getSymbol(), sb.toString());
            return;
        }

        //basic backtracking ( do, recurse , undo )
        sb.append('0');
        generateCode(cur.getLeft(), sb);
        sb.deleteCharAt(sb.length()-1);

        sb.append('1');
        generateCode(cur.getRight(), sb);
        sb.deleteCharAt(sb.length()-1);
    }

    public Node getRoot() {
        return root;
    }
    public HashMap<Long, String> getCode() {
        return code;
    }
}
