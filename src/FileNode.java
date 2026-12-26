// Represents a file node
public class FileNode extends Node {

    // File size in bytes
    private long size;

    // File content as text
    private String content;

    // Constructor: sets name, parent, and initial size
    public FileNode(String name, Directory parent, long size) {
        super(name, parent);
        this.size = size;
        this.content = ""; // empty file by default
    }

    // Writes new content to the file and updates size
    public void write(String newContent) {
        this.content = newContent;
        this.size = newContent.length(); // size = number of characters
    }

    // Returns file content
    public String getContent() {
        return content;
    }

    // Sets file size (used by touch)
    public void setSize(long size) {
        this.size = size;
    }

    // This node is not a directory
    @Override
    public boolean isDirectory() {
        return false;
    }

    // Returns file size
    @Override
    public long getSize() {
        return size;
    }
}
