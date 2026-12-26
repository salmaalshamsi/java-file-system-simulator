import java.util.ArrayList;
import java.util.List;
import java.util.*;

// Represents a directory node
public class Directory extends Node {

    // Stores children: name → Node (file or directory)
    private final Map<String, Node> children;

    // Constructor: sets name, parent, and initializes children map
    public Directory(String name, Directory parent) {
        super(name, parent);
        this.children = new LinkedHashMap<>(); // keep insertion order
    }


    // Returns the map of children
    public Map<String, Node> getChildren() {
        return children;
    }


    // Adds a child node
    public void addChild(Node child) {
        children.put(child.getName(), child);
    }

    // Add a child node to this directory
    public void addChild(String name, Node child) {
        children.put(name, child);
    }


    // Removes a child by name
    public void removeChild(String name) {
        children.remove(name);
    }

    // Returns a child if exists (null if not found)
    public Node getChild(String name) {
        return children.get(name);
    }

    // Returns true if directory has no children
    public boolean isEmpty() {
        return children.isEmpty();
    }

    public List<Node> getChildrenSorted() {
        // return children in insertion order
        return new ArrayList<>(children.values());
    }


    // This node is a directory
    @Override
    public boolean isDirectory() {
        return true;
    }

    // Directory size = sum of all children sizes
    @Override
    public long getSize() {
        long total = 0;
        for (Node child : children.values()) {
            total += child.getSize();
        }
        return total;
    }
}
