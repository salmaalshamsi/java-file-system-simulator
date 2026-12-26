// Base abstract class for both files and directories
public abstract class Node {

    // Node name (file or directory)
    protected String name;

    // Parent directory that contains this node
    protected Directory parent;

    // Constructor: sets name and parent
    public Node(String name, Directory parent) {
        this.name = name;
        this.parent = parent;
    }

    // Returns the name of the node
    public String getName() {
        return name;
    }

    // Returns parent directory
    public Directory getParent() {
        return parent;
    }

    // Changes parent directory
    public void setParent(Directory parent) {
        this.parent = parent;
    }

    // Must be implemented: is this a directory?
    public abstract boolean isDirectory();

    // Must be implemented: returns size of this node
    public abstract long getSize();
}
