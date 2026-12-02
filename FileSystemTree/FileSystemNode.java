/**
 * Represents a node in a file system tree.
 * Both folders and files share a name and a reference to their parent folder.
 */
public abstract class FileSystemNode {

    private String name;
    private FolderNode parent;

    public FileSystemNode(String name, FolderNode parent) {
        this.name = name;
        this.parent = parent;
    }

    /**
     * Returns the folder that directly contains this node,
     * or null if this is the root.
     */
    public FolderNode getParent() {
        return parent;
    }

    /**
     * Returns the simple name of this node (no path).
     */
    public String getName() {
        return name;
    }

    /**
     * Indicates whether this node represents a folder.
     * Implementations in subclasses should return true for folders and false for files.
     */
    public abstract boolean isFolder();

    /**
     * ELI5: How many folders do you have to climb out of to reach the top folder?
     * The top folder (the root) is 0. Anything directly inside it is 1.
     * Anything inside that is 2, and so on.
     *
     * Tip: getParent() takes you one step up. The top folder's parent is null.
     */
    public int getDepth() {
        int count = 0;
        FileSystemNode current = this;
        while (current.getParent() != null) {
            current = current.getParent();
            count++;
        }
        return count;
    }

    /**
     * Computes the longest downward distance from this node to any descendant node.
     * Leaf nodes (files or empty folders) should have value 0.
     */
    public abstract int getHeight();

    /**
     * Computes the total size contributed by this node and all descendants.
     * For a file this is its own size; for a folder this is the sum of all contained files.
     */
    public abstract int getSize();

    /**
     * Counts how many nodes are included when starting at this node
     * and following all child links recursively, including this node itself.
     */
    public abstract int getTotalNodeCount();

    /**
     * ELI5: Write out the full address of this file or folder, starting from the
     * top folder, with a "/" between each name. It works like a street address.
     *
     *   the top folder                      ->  "/"
     *   folder "docs" inside the top folder ->  "/docs"
     *   file "notes.txt" inside "docs"      ->  "/docs/notes.txt"
     *
     * Careful: the top folder is already named "/", so don't end up with "//docs".
     * A folder's address may end with an extra "/" (like "/docs/") or not.
     * Both are marked correct, so do whichever is easier.
     */
    @Override
    public String toString() {
        int depth = this.getDepth();
        String[] pathNames = new String[depth];

        FileSystemNode current = this;

        for (int i = depth - 1; i >= 0; i--) {
            pathNames[i] = current.getName();
            current = current.getParent();
        }

        StringBuilder result = new StringBuilder();
        result.append("/");
        for (int i = 0; i < depth; i++) {
            result.append(pathNames[i]);
            result.append("/");
        }
        return result.toString();
    }
}
