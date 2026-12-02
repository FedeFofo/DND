/**
 * Represents an entire file system hierarchy.
 * This class owns the root directory and can provide access to it.
 */
public class FileSystemTree {

    private FolderNode root;

    /**
     * Constructs a file system with a single root directory.
     * The root has no parent and is named "/".
     */
    public FileSystemTree() {
        this.root = new FolderNode("/", null);
    }

    /**
     * ELI5: Hand back the top folder so other code can start exploring from it.
     */
    public FolderNode getRoot() {
        return root;
    }
}
