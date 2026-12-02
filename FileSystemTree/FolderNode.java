import java.util.ArrayList;
import java.util.List;

/**
 * Represents a directory in the file system tree.
 * A directory can contain other directories and files as children.
 */
public class FolderNode extends FileSystemNode {

    private List<FileSystemNode> children;

    public FolderNode(String name, FolderNode parent) {
        super(name, parent);
        this.children = new ArrayList<>();
    }

    @Override
    public boolean isFolder() {
        return true;
    }

    /**
     * ELI5: Hand back the list of things sitting directly inside this folder.
     * Handing back the list you already have is fine. No copy is needed.
     */
    public List<FileSystemNode> getChildren() {
        return children;
    }

    /**
     * ELI5: Look through the things sitting directly inside this folder for one
     * with this name.
     *   Found it  -> hand it back.
     *   Not there -> hand back null.
     * Only look in this folder. Do not look inside its sub-folders.
     */
    public FileSystemNode getChildByName(String childName) {
        for (FileSystemNode fileSystemNode : children) {
            if (fileSystemNode.getName().equals(childName)) {
                return fileSystemNode;
            }
        }
        return null;
    }

    /**
     * ELI5: Put a new file in this folder, unless something in here (a file OR a
     * folder) already has that name.
     *   Name is free  -> add the file and answer true.
     *   Name is taken -> add nothing and answer false.
     *
     * Make the file with: new FileNode(this, fileName, size)
     * You do NOT need to check for strange names or negative sizes.
     */
    public boolean addFile(String fileName, int size) {
        if (getChildByName(fileName) != null) {
            return false;
        }

        FileNode added = new FileNode(this, fileName, size);
        children.add(added);
        return true;
    }

    /**
     * ELI5: Put a new, empty folder in this folder, unless something in here
     * (a file OR a folder) already has that name.
     *   Name is free  -> add the folder and answer true.
     *   Name is taken -> add nothing and answer false.
     *
     * Make the folder with: new FolderNode(folderName, this)
     * You do NOT need to check for strange names.
     */
    public boolean addFolder(String folderName) {
        if (getChildByName(folderName) != null) {
            return false;
        }
        
        FolderNode added = new FolderNode(folderName, this);
        children.add(added);
        return true;
    }

    /**
     * STRETCH CHALLENGE (5% of the overall grade) -- used by the Navigator "find" command.
     *
     * ELI5: Go on a treasure hunt for a name. Look at everything inside this folder,
     * then inside its sub-folders, then inside theirs, all the way down.
     * Files and folders both count.
     *   Every time you find one -> print its full address: System.out.println(thatNode)
     *   Found at least one      -> answer true.
     *   Found none              -> answer false.
     *
     * Only things INSIDE this folder count. This folder itself is never a match.
     */
    public boolean containsNameRecursive(String searchName) {
        boolean found = false;

        for (FileSystemNode fileSystemNode : children) {
            if (fileSystemNode.getName().equals(searchName)) {
                System.out.println(fileSystemNode);
                found = true;
            }

            if (fileSystemNode.isFolder()) {
                FolderNode subFolder = (FolderNode) fileSystemNode;
                if (subFolder.containsNameRecursive(searchName)) {
                    found = true;
                }
            }
        }

        return found;
    }

    /**
     * ELI5: How many levels of stuff are underneath this folder?
     *   an empty folder                              -> 0
     *   a folder holding only files or empty folders -> 1
     *   anything else                                -> 1 + the biggest height of the things inside
     *
     * Tip: every child already knows its own getHeight().
     */
    @Override
    public int getHeight() {
        if (children.size() == 0) {
            return 0;
        }

        int tallest = 0;
        for (FileSystemNode fileSystemNode : children) {
            int childHeight = fileSystemNode.getHeight();
            if (childHeight > tallest) {
                tallest = childHeight;
            }
        }
        return 1 + tallest;
    }

    /**
     * ELI5: Add up the sizes of all the files in this folder, including the files
     * in its sub-folders, all the way down. An empty folder is 0.
     *
     * Tip: every child already knows its own getSize(), so ask each one and add
     * up the answers.
     */
    @Override
    public int getSize() {
        int sum = 0;

        for (FileSystemNode fileSystemNode : children) {
            sum += fileSystemNode.getSize();
        }

        return sum;
    }

    /**
     * ELI5: Count this folder itself (that's 1), plus every file and folder inside
     * it, all the way down. An empty folder is 1.
     *
     * Tip: every child already knows its own getTotalNodeCount(), so ask each one
     * and add up the answers.
     */
    @Override
    public int getTotalNodeCount() {
        int total = 1;

        for (FileSystemNode fileSystemNode : children) {
            total += fileSystemNode.getTotalNodeCount();
        }

        return total;
    }
}