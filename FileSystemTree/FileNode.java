/**
 * Represents a file in the file system tree.
 * A file is a leaf node that has a fixed size and no children.
 */
public class FileNode extends FileSystemNode {

    private int size;

    /**
     * Constructs a file with a given parent, name, and size in bytes (or units).
     * Note the argument order: the parent comes FIRST here, unlike FolderNode(name, parent).
     */
    public FileNode(FolderNode parent, String name, int size) {
        super(name, parent);
        this.size = size;
    }

    @Override
    public boolean isFolder() {
        return false;
    }

    /**
     * Returns the stored size for this file.
     */
    public int getFileSize() {
        return size;
    }

    @Override
    public int getHeight() {
        // Files are leaf nodes and therefore have value 0.
        return 0;
    }

    /**
     * ELI5: How big is this file? It is just the size the file was created with.
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * ELI5: How many things is this? A file is one thing, so the answer is always 1.
     */
    @Override
    public int getTotalNodeCount() {
        return 1;
    }
}
