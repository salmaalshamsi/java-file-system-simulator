import java.util.Scanner;

// Main class to interact with the file system
public class Main {
    public static void main(String[] args) {
        System.out.println(Color.CYAN("👋 Welcome to the File System"));
        System.out.println(Color.YELLOW("   Type help to display available commands."));
        FileSystem fs = new FileSystem(); // our file system object
        Scanner scanner = new Scanner(System.in);

        while (true) {
            // print prompt with current path
            System.out.print(fs.getCurrentPath() + "$ ");

            // read user input line
            String line = scanner.nextLine().trim();

            // skip empty lines
            if (line.isEmpty()) {
                continue;
            }

            // exit program
            if (line.equals("exit") || line.equals("quit")) {
                System.out.println(Color.YELLOW("👋 Exiting..."));
                break;
            }

            // handle echo "text" > file
            if (line.startsWith("echo ")) {
                handleEcho(fs, line);
                continue;
            }

            // handle grep "pattern" file
            if (line.startsWith("grep ")) {
                handleGrep(fs, line);
                continue;
            }

            // split command and arguments
            String[] parts = line.split("\\s+");
            String cmd = parts[0];

            // pwd
            if (cmd.equals("pwd")) {
                fs.pwd();
            }
            // ls
            else if (cmd.equals("ls")) {
                fs.ls();
            }
            // mkdir  (supports: mkdir name  AND  mkdir -p path)
            else if (cmd.equals("mkdir")) {
                if (parts.length < 2) {
                    System.out.println(Color.RED("Usage: mkdir <name> or mkdir -p <path>"));
                } else {
                    // everything after "mkdir "
                    String arg = line.substring(5).trim(); // 5 = length of "mkdir"
                    fs.mkdir(arg);
                }
            }
            // cd
            else if (cmd.equals("cd")) {
                if (parts.length < 2) {
                    // go to root if no path
                    fs.cd("/");
                } else {
                    fs.cd(parts[1]);
                }
            }
            else if (cmd.equals("help")) {
                fs.help();
            }
            // touch <fileName> <size>
            else if (cmd.equals("touch")) {
                if (parts.length < 3) {
                    System.out.println(Color.RED("Usage: touch <fileName> <size>"));
                } else {
                    try {
                        long size = Long.parseLong(parts[2]);
                        fs.touch(parts[1], size);
                    } catch (NumberFormatException e) {
                        System.out.println(Color.RED("Size must be a number"));
                    }
                }
            }
            // rm or rm -r
            else if (cmd.equals("rm")) {
                if (parts.length < 2) {
                    System.out.println(Color.RED("Usage: rm <name> or rm -r <name>"));
                } else if (parts.length >= 3 && parts[1].equals("-r")) {
                    // rm -r name
                    fs.rmRecursive(parts[2]);
                } else {
                    // rm name
                    fs.rm(parts[1]);
                }
            }
            // tree
            else if (cmd.equals("tree")) {
                fs.tree();
            }
            // du
            else if (cmd.equals("du")) {
                fs.du();
            }
            // unknown command
            else {
                System.out.println(Color.RED("Unknown command: " + cmd));
            }
        }

        scanner.close();
    }

    // Handle echo "text" > fileName
    private static void handleEcho(FileSystem fs, String line) {
        // expected format: echo "text" > fileName
        int firstQuote = line.indexOf('"');
        int lastQuote = line.lastIndexOf('"');

        if (firstQuote == -1 || lastQuote == -1 || firstQuote == lastQuote) {
            System.out.println("Usage: echo \"text\" > fileName");
            return;
        }

        // extract text between quotes
        String text = line.substring(firstQuote + 1, lastQuote);

        // find '>' symbol
        int greaterPos = line.indexOf('>', lastQuote);
        if (greaterPos == -1) {
            System.out.println("Usage: echo \"text\" > fileName");
            return;
        }

        // extract file name after '>'
        String fileName = line.substring(greaterPos + 1).trim();
        if (fileName.isEmpty()) {
            System.out.println("Usage: echo \"text\" > fileName");
            return;
        }

        fs.echo(text, fileName);
    }

    // Handle grep "pattern" fileName
    private static void handleGrep(FileSystem fs, String line) {
        // expected format: grep "pattern" fileName
        int firstQuote = line.indexOf('"');
        int lastQuote = line.lastIndexOf('"');

        if (firstQuote == -1 || lastQuote == -1 || firstQuote == lastQuote) {
            System.out.println("Usage: grep \"pattern\" fileName");
            return;
        }

        // extract pattern between quotes
        String pattern = line.substring(firstQuote + 1, lastQuote);

        // text after closing quote should contain file name
        String after = line.substring(lastQuote + 1).trim();
        if (after.isEmpty()) {
            System.out.println("Usage: grep \"pattern\" fileName");
            return;
        }

        String fileName = after.split("\\s+")[0];

        fs.grep(pattern, fileName);
    }

}
