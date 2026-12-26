import java.util.List;
import java.util.Scanner;

// Main file system class
public class FileSystem {

    // Root directory ("/")
    private Directory root;

    // Current working directory
    private Directory current;

    // Constructor: creates root and sets current to root
    public FileSystem() {
        root = new Directory("/", null);
        current = root;
    }

    // Helper: get current path as String

    // Returns current path like /home or /home/user
    public String getCurrentPath() {
        // Special case: root directory
        if (current == root) {
            return "/";
        }

        StringBuilder sb = new StringBuilder();
        Directory temp = current;

        // Build path from current up to root
        while (temp != null && temp != root) {
            sb.insert(0, "/" + temp.getName());
            temp = temp.getParent();
        }

        // Now sb already starts with "/", for example: /home or /home/user
        return sb.toString();
    }



    // Print working directory (absolute path)
    public void pwd() {
        System.out.println(getCurrentPath());
    }

    // List contents of current directory
    public void ls() {
        List<Node> children = current.getChildrenSorted();

        if (children.isEmpty()) {
            // nothing to print
            return;
        }

        StringBuilder sb = new StringBuilder();

        // print directories
        for (Node child : children) {
            if (child.isDirectory()) {
                sb.append(child.getName()).append("/");
                sb.append("   ");
            }
        }

        // print files
        for (Node child : children) {
            if (!child.isDirectory()) {
                sb.append(child.getName())
                        .append(" (")
                        .append(child.getSize())
                        .append("B)");
                sb.append("   ");
            }
        }

        // remove last spaces if any
        String output = sb.toString().trim();

        System.out.println(output);
    }



    // Create directory (normal mkdir or mkdir -p)
// Create directory (normal mkdir, mkdir -p, or multiple names)
    public void mkdir(String input) {

        // trim input
        input = input.trim();

        // Case: starts with -p (mkdir -p a/b/c)
        if (input.startsWith("-p ")) {
            String path = input.substring(3).trim();
            if (path.isEmpty()) {
                System.out.println(Color.RED("Invalid mkdir command"));
                return;
            }
            createPathWithParents(path);
            return;
        }

        // Otherwise: mkdir with one or multiple names
        String[] names = input.split("\\s+");

        for (String name : names) {
            // each name: create simple directory
            createSingleDirectory(name);
        }
    }


    private void createSingleDirectory(String name) {
        // directory already exists or no
        if (current.getChildren().containsKey(name)) {
            System.out.println("Error: 📁'" + Color.BLUE(name) + "' already exists.");
            return; // do nothing
        }

        Directory newDir = new Directory(name, current);
        current.addChild(name, newDir);
    }

    // Create all missing parent directories for a path (mkdir -p)
    private void createPathWithParents(String path) {

        // start from current directory unless path begins with '/'
        Directory start = current;
        if (path.startsWith("/")) {
            start = root;
            path = path.substring(1); // remove leading '/'
        }

        // split the full path into directory names
        String[] dirs = path.split("/");

        Directory curr = start;

        for (String d : dirs) {

            if (d.isEmpty()) continue; // skip empty parts

            // if directory already exists → move into it
            if (curr.getChildren().containsKey(d)) {

                Node child = curr.getChildren().get(d);

                // must be a directory, not a file
                if (child.isDirectory()) {
                    curr = (Directory) child; // go into this directory
                } else {
                    System.out.println(Color.RED("Cannot create 📁 directory inside a 📄file."));
                    return;
                }
            }
            else {
                // directory does not exist → create it
                Directory newDir = new Directory(d, curr);
                curr.addChild(d, newDir);
                curr = newDir;  // move into the newly created directory
            }
        }
    }




    // Create or update a file in current directory
    // size is in bytes (long)
    public void touch(String path, long size) {
        if (path == null || path.isEmpty()) {
            System.out.println(Color.RED("Invalid 📄file name"));
            return;
        }

        Directory dir = current;
        String fileName = path;

        int slash = path.lastIndexOf('/');
        if (slash != -1) {
            String dirPart = path.substring(0, slash);
            fileName = path.substring(slash + 1);

            Directory target = resolvePath(dirPart);
            if (target == null) {
                System.out.println("Error: Path 📁'" +Color.BLUE( dirPart) + "' not found.");
                return;
            }
            dir = target;
        }

        Node existing = dir.getChild(fileName);

        if (existing == null) {
            // create new file in the resolved directory
            FileNode file = new FileNode(fileName, dir, size); // (name, parent, size)
            dir.addChild(file);
        } else {
            if (existing.isDirectory()) {
                System.out.println("Cannot touch a directory: 📁" + Color.BLUE(fileName));
            } else {
                // update file size
                ((FileNode) existing).setSize(size);
            }
        }
    }



    // Change current directory (supports relative & absolute paths)
    public void cd(String path) {
        if (path == null) {
            current = root;   // null → go to root
            return;
        }

        // remove extra spaces
        path = path.trim();

        // empty or "/" → go to root
        if (path.isEmpty() || path.equals("/")) {
            current = root;
            return;
        }

        // special case: stay in the same directory
        if (path.equals(".")) {
            return;
        }

        // special case: go to parent directory
        if (path.equals("..")) {
            if (current.getParent() != null) {
                current = current.getParent();  // go up one level
            } else {
                current = root;                // if we are at root, stay at root
            }
            return;
        }

        // Case 1: simple name without "/" (example: cd home, cd docs)
        if (!path.contains("/")) {

            Node child = current.getChild(path);

            // no such child at all
            if (child == null) {
                System.out.println(Color.RED("Error: Path '📁" + path + "' not found."));
                return;
            }

            // exists but is a file
            if (!child.isDirectory()) {
                System.out.println(Color.RED("Error: 📁'" + path + "' is not a directory."));
                return;
            }

            // valid directory
            current = (Directory) child;
            return;
        }

        // Case 2: full/relative path containing "/" → use resolvePath
        Directory target = resolvePath(path);

        // path does NOT exist
        if (target == null) {
            System.out.println(Color.RED("Error: Path 📁'" + path + "' not found."));
            return;
        }

        // valid directory
        current = target;
    }




    // Helper: resolve path to a Directory (supports "/", ".", "..")
    public Directory resolvePath(String path) {

        Directory dir;

        // absolute path → start from root
        if (path.startsWith("/")) {
            dir = root;
            path = path.substring(1);  // remove leading "/"
        }
        else {
            // relative
            dir = current;
        }

        if (path.isEmpty()) {
            return dir;
        }

        String[] parts = path.split("/");

        for (String part : parts) {
            if (part.isEmpty() || part.equals(".")) {
                continue;   // stay in same directory
            }
            else if (part.equals("..")) {
                if (dir.getParent() != null) {
                    dir = dir.getParent();
                }
            }
            else {
                Node child = dir.getChild(part);

                // child does not exist
                if (child == null) {
                    return null;
                }

                // exists but is a file
                if (!child.isDirectory()) {
                    return null;
                }

                // move down
                dir = (Directory) child;
            }
        }

        return dir;
    }


    // Write content to a file (echo "text" > file)
    public void echo(String text, String path) {
        if (path == null || path.isEmpty()) {
            System.out.println(Color.RED("Invalid 📄 file name"));
            return;
        }

        Directory dir = current;
        String fileName = path;

        int slash = path.lastIndexOf('/');
        if (slash != -1) {
            String dirPart = path.substring(0, slash);
            fileName = path.substring(slash + 1);

            Directory target = resolvePath(dirPart);
            if (target == null) {
                System.out.println("Error: Path 📁'" + Color.BLUE(dirPart)+ "' not found.");
                return;
            }
            dir = target;
        }

        Node existing = dir.getChild(fileName);

        if (existing == null) {
            // create new file and write text
            FileNode file = new FileNode(fileName, dir, text.length());
            file.write(text);              // updates content + size
            dir.addChild(file);
        } else {
            if (existing.isDirectory()) {
                System.out.println("Cannot write to a directory: 📁" + Color.BLUE(fileName));
            } else {
                FileNode file = (FileNode) existing;
                file.write(text);          // overwrite content + size
            }
        }
    }



    // Remove file or empty directory
    public void rm(String name) {
        if (name == null || name.isEmpty()) {
            System.out.println(Color.RED("Invalid name"));
            return;
        }

        Node node = current.getChild(name);

        if (node == null) {
            System.out.println(Color.RED("Error: '" + name + "' not found." ));
            return;
        }

        if (node.isDirectory()) {
            Directory dir = (Directory) node;
            if (!dir.isEmpty()) {
                System.out.println("Error: Cannot remove directory 📁'" + Color.BLUE(name) + "'. It is not empty.");
                return;
            }
        }

        current.removeChild(name);
    }

    // Remove file or directory recursively (rm -r)
    public void rmRecursive(String name) {
        if (name == null || name.isEmpty()) {
            System.out.println(Color.RED("Invalid name"));
            return;
        }

        Node node = current.getChild(name);

        if (node == null) {
            System.out.println(Color.RED("Error: '" + name + "' not found."));
            return;
        }

        // Just removing the child from parent is enough.
        // All subtree becomes unreachable and will be garbage collected.
        current.removeChild(name);
    }

    // Print directory tree starting from current directory
    public void tree() {
        System.out.println("."); // current directory
        printTree(current, "");
    }

    // Helper: recursively print directory tree
    private void printTree(Directory dir, String indent) {
        List<Node> children = dir.getChildrenSorted();
        int size = children.size();

        for (int i = 0; i < size; i++) {
            Node child = children.get(i);
            boolean isLast = (i == size - 1);

            // Choose branch symbol
            String branch = isLast ? "└── " : "├── ";

            // Print child name
            if (child.isDirectory()) {
                System.out.println(indent + branch + Color.BLUE(child.getName() )+ "/");
                // Extend indent for next level
                String newIndent = indent + (isLast ? "    " : "│   ");
                printTree((Directory) child, newIndent);
            } else {
                System.out.println(indent + branch + Color.green(child.getName())+ " (" + child.getSize() + "B)");
            }
        }
    }

    // Show total size of current directory
    public void du() {
        long totalSize = current.getSize();
        System.out.println("Total size: " + totalSize + "B");
    }

    // Search for pattern inside a file using KMP
    public void grep(String pattern, String fileName) {
        if (pattern == null || pattern.isEmpty()) {
            System.out.println(Color.RED("Invalid pattern"));
            return;
        }

        Node node = current.getChild(fileName);

        if (node == null || node.isDirectory()) {
            System.out.println("File not found: 📄" + Color.green(fileName));
            return;
        }

        FileNode file = (FileNode) node;
        String text = file.getContent();

        boolean found = kmpSearch(text, pattern);

        if (found) {
            System.out.println("Pattern \"" + pattern + "\" found in 📄" + Color.green(fileName) + ".");
        } else {
            System.out.println("Pattern \"" + pattern + "\" not found in 📄" + Color.green(fileName) + ".");
        }
    }


    // KMP METHODS


    // Builds LPS (Longest Prefix Suffix) array for pattern
    private int[] buildLPS(String pattern) {
        int n = pattern.length();
        int[] lps = new int[n];
        int len = 0; // length of the previous longest prefix suffix
        int i = 1;

        while (i < n) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }

        return lps;
    }

    // KMP search: returns true if pattern exists in text
    private boolean kmpSearch(String text, String pattern) {
        if (pattern.length() == 0) return true;
        if (text.length() == 0) return false;

        int[] lps = buildLPS(pattern);
        int i = 0; // index for text
        int j = 0; // index for pattern

        while (i < text.length()) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++;
                j++;

                if (j == pattern.length()) {
                    return true; // pattern found
                }
            } else {
                if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i++;
                }
            }
        }

        return false; // not found
    }
    public void help() {
        boolean done = false;
        System.out.println("""
                    📙 Available Commands
                    ────────────────────────
                    📁  mkdir  📄  touch
                    📝  echo    🔍  grep
                    📂  tree      📈  du
                    🚮  rm         📌  pwd
                    🚀  cd""");
        while(!done) {
            System.out.print(Color.MAGENTA("Please enter the function name or E to exit help space: "));
            Scanner scnr = new Scanner(System.in);
            String function = scnr.next().toLowerCase();
            if (function.equals("mkdir")) {
                System.out.println(Color.MAGENTA("mkdir") + " Create a new directory");
            }
            else if (function.equals("touch")) {
                System.out.println(Color.MAGENTA("touch") + " Create a new file");
            }
            else if (function.equals("echo")) {
                System.out.println(Color.MAGENTA("echo") + " Write text to a file");
            }
            else if (function.equals("grep")) {
                System.out.println(Color.MAGENTA("grep") + " Search inside files");
            }
            else if (function.equals("tree")) {
                System.out.println(Color.MAGENTA("tree") + " Display directory tree");
            }
            else if (function.equals("du")) {
                System.out.println(Color.MAGENTA("du") + " Disk usage");
            }
            else if (function.equals("rm")) {
                System.out.println(Color.MAGENTA("rm") + " Remove file/directory");
            }
            else if (function.equals("pwd")) {
                System.out.println(Color.MAGENTA("pwd") + " Show current path");
            }
            else if (function.equals("cd")) {
                System.out.println(Color.MAGENTA("cd") + " Change directory");
            }
            else if (function.equals("e")) {
                System.out.println("👋 Exiting help space...");
                done = true;
                //System.exit(0);
            }
            else {
                System.out.println("❌ Unknown command");
            }
        }
    }
}
