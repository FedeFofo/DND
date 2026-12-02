import java.util.Scanner;
import java.util.List;

/**
 * Handles interactive navigation of the file system
 * This class reads commands from standard input, interprets them,
 * and invokes operations on the current directory node.
 *
 * Commands must never crash on bad input. If an argument is missing, a name
 * does not exist, or a size is not a whole number, print a short message and
 * leave the file system and the current directory unchanged.
 *
 * Grading note: the "find" command is the STRETCH CHALLENGE and is worth
 * 5% of the overall grade. Every other command is part of the core assignment.
 */
public class Navigator {

    private final FileSystemTree fileSystem;
    private FolderNode currentDirectory;
    private boolean shouldExit;

    /**
     * Constructs a navigator for a given file system tree.
     * The starting location is the root directory.
     */
    public Navigator(FileSystemTree fst) {
        this.fileSystem = fst;
        this.currentDirectory = fst.getRoot();
        this.shouldExit = false;
    }

    /**
     * Launches the interactive shell on a new, empty file system.
     * Type "quit" to exit.
     */
    public static void main(String[] args) {
        Navigator navigator = new Navigator(new FileSystemTree());
        navigator.run();
    }

    /**
     * Starts a command loop that repeatedly reads a line of input,
     * interprets it as a command with arguments, and executes it until
     * a request to terminate is received (or the input runs out).
     */
    public void run() {
        shouldExit = false;
        Scanner kb = new Scanner(System.in);

        while (!shouldExit && kb.hasNextLine()) {
            // Prompt can be customized to show current path if desired.
            String line = kb.nextLine();
            processUserInputString(line);
        }

        kb.close();
    }

    /**
     * ELI5: Walk to a different folder. The one argument says where to go:
     *   cd .             stay where you are
     *   cd ..            go up one folder (already at the top folder? stay put)
     *   cd docs          go into "docs", which is inside the current folder
     *   cd /             jump straight to the top folder
     *   cd /docs         starts with "/", so start walking from the top folder
     *   cd docs/reports  several steps: take them one at a time, left to right
     *   cd ../src        go up one, then into "src"
     *
     * If any step names something that is not there, or is a file instead of a
     * folder, print a message and stay in the folder you started in.
     */
    private void cd(String[] args) {
        if (args.length != 1) {
            System.out.println("Use cd with one argument (where to go).");
            return;
        }

        String path = args[0];
        FolderNode position = currentDirectory;

        if (path.substring(0, 1).equals("/")) {
            position = fileSystem.getRoot();
            path = path.substring(1);
        }

        while (path.length() > 0) {
            String step;
            int slash = path.indexOf("/");

            if (slash == -1) {
                step = path;
                path = "";
            } else {
                step = path.substring(0, slash);
                path = path.substring(slash + 1);
            }

            if (step.equals("") || step.equals(".")) {
                continue;
            } else if (step.equals("..")) {
                if (position.getParent() != null) {
                    position = position.getParent();
                }
            } else {
                FileSystemNode next = position.getChildByName(step);

                if (next == null) {
                    System.out.println("No folder with name \"" + step + "\".");
                    return;
                }
                if (!next.isFolder()) {
                    System.out.println("\"" + step + "\" is not a folder.");
                    return;
                }

                position = (FolderNode) next;
            }
        }

        currentDirectory = position;
    }

    /**
     * ELI5: Print the name of each thing sitting directly inside the current
     * folder, one name per line. No special formatting is needed.
     */
    private void ls(String[] args) {
        for (FileSystemNode fileSystemNode : currentDirectory.getChildren()) {
            System.out.println(fileSystemNode.getName());
        }
    }

    /**
     * ELI5: Make a new, empty folder inside the current folder.
     * Usage: mkdir <name>      Example: mkdir docs
     *
     * Tip: currentDirectory.addFolder(...) does the real work and tells you
     * (true or false) whether it worked.
     * If the name is missing or already taken, print a message.
     */
    private void mkdir(String[] args) {
        if (args.length == 0) {
            System.out.println("Use mkdir with an argument (name of folder to be created).");
            return;
        }

        boolean worked = currentDirectory.addFolder(args[0]);

        if (!worked) {
            System.out.println("Name \"" + args[0] + "\" already exists.");
        }
    }

    /**
     * ELI5: Make a new file inside the current folder, with a name and a size.
     * Usage: touch <name> <size>      Example: touch notes.txt 100
     *
     * Tip: currentDirectory.addFile(...) does the real work and tells you
     * (true or false) whether it worked.
     * If the name or size is missing, the size is not a whole number, or the name
     * is already taken, print a message.
     */
    private void touch(String[] args) {
        if (args.length < 2) {
            System.out.println("Use touch with arguments (name of file to be created, and file size).");
            return;
        }

        int filesize;

        try {
           filesize = Integer.parseInt(args[1]); 
        } catch (NumberFormatException e) {
            System.out.println("Size must be a whole number");
            return;
        }

        boolean worked = currentDirectory.addFile(args[0], filesize);

        if (!worked) {
            System.out.println("Name \"" + args[0] + "\" already exists.");
        }
    }

    /**
     * STRETCH CHALLENGE (5% of the overall grade): the "find" command.
     *
     * ELI5: Hunt for a name everywhere under the current folder and print the full
     * address of each file or folder that has it, one per line.
     * Usage: find <name>      Example: find notes.txt
     *
     * Tip: currentDirectory.containsNameRecursive(...) does the hunting and the
     * printing (it is part of this stretch challenge). If it answers false,
     * print a short "not found" message.
     */
    private void find(String[] args) {
        if (args.length == 0) {
            System.out.println("Use find with an argument (name of file/folder to be found).");
            return;
        }

        boolean worked = currentDirectory.containsNameRecursive(args[0]);

        if (!worked) {
            System.out.println("Name \"" + args[0] + "\" not found.");
        }
    }

    /**
     * ELI5: Print the full address of the folder you are standing in.
     * Example: /docs/reports
     *
     * Tip: printing currentDirectory uses its toString(), which builds the address.
     */
    private void pwd(String[] args) {
        System.out.println(currentDirectory);
    }

    /**
     * ELI5: Print the name of everything under the current folder, one name per
     * line. Things inside a folder go underneath it, pushed a few spaces to the
     * right, so you can see what is inside what. For example:
     *
     *   docs
     *       reports
     *           q1.txt
     *       notes.txt
     *   main.java
     *
     * Plain spaces are enough. You do NOT need flags, depth limits, or fancy
     * branch characters.
     */
    private void tree(String[] args) {
        int initialDepth = currentDirectory.getDepth();

        for (FileSystemNode fileSystemNode : currentDirectory.getChildren()) {
            printTree(fileSystemNode, initialDepth);
        }
    }

    private void printTree(FileSystemNode fileSystemNode, int initialDepth) {
        String indentation = "";
        for (int i = 0; i < initialDepth - fileSystemNode.getDepth() - 1; i++) {
            indentation += "    ";
        }
        System.out.println(indentation + fileSystemNode.getName());
        if (fileSystemNode.isFolder()) {
            FolderNode folderNode = (FolderNode) fileSystemNode;
            List<FileSystemNode> children = folderNode.getChildren();
            for (FileSystemNode child : children) {
                printTree(child, initialDepth);
            }
        }
    }

    /**
     * ELI5: Print how many files and folders there are from here down, counting
     * the current folder itself.
     *
     * Tip: currentDirectory.getTotalNodeCount() already works this out.
     */
    private void count(String[] args) {
        System.out.println(currentDirectory.getTotalNodeCount());
    }

    /**
     * ELI5: Print the sizes of all the files from here down, added together.
     *
     * Tip: currentDirectory.getSize() already works this out.
     */
    private void size(String[] args) {
        System.out.println(currentDirectory.getSize());
    }

    /**
     * ELI5: Print how many folders deep you are. The top folder is 0.
     *
     * Tip: currentDirectory.getDepth() already works this out.
     */
    private void depth(String[] args) {
        System.out.println(currentDirectory.getDepth());
    }

    /**
     * ELI5: Print how many levels of stuff are underneath the current folder.
     * An empty folder is 0.
     *
     * Tip: currentDirectory.getHeight() already works this out.
     */
    private void height(String[] args) {
        System.out.println(currentDirectory.getHeight());
    }

    /**
     * Signals that the interactive loop should terminate after the current command.
     */
    private void quit(String[] args) {
        shouldExit = true;
    }

    /**
     * Interprets a line of user input by splitting it into a command and arguments,
     * then forwarding control to the appropriate helper method.
     *
     * Example inputs and how they are interpreted:
     *   "ls"
     *       -> command: "ls"
     *          args: []
     *
     *   "mkdir docs"
     *       -> command: "mkdir"
     *          args: ["docs"]
     *
     *   "touch notes.txt 100"
     *       -> command: "touch"
     *          args: ["notes.txt", "100"]
     *
     *   "cd .."
     *       -> command: "cd"
     *          args: [".."]
     */
    public void processUserInputString(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        String[] parts = line.trim().split("\\s+");
        String command = parts[0];
        String[] args = new String[parts.length - 1];
        System.arraycopy(parts, 1, args, 0, args.length);

        switch (command) {
            case "cd":
                cd(args);
                break;
            case "ls":
                ls(args);
                break;
            case "mkdir":
                mkdir(args);
                break;
            case "touch":
                touch(args);
                break;
            case "find": // STRETCH CHALLENGE (5% of the overall grade)
                find(args);
                break;
            case "pwd":
                pwd(args);
                break;
            case "tree":
                tree(args);
                break;
            case "count":
                count(args);
                break;
            case "size":
                size(args);
                break;
            case "depth":
                depth(args);
                break;
            case "height":
                height(args);
                break;
            case "quit":
                quit(args);
                break;
            default:
                // Unknown commands can be reported back to the user.
                System.out.println("Unrecognized command: " + command);
        }
    }
}
