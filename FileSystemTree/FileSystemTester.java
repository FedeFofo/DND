import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Small manual tester for the file-system implementation.
 *
 * This does NOT use JUnit. It runs a series of operations, compares the
 * observed behavior with the expected behavior, and prints [PASS] or [FAIL]
 * for each check, followed by a summary.
 *
 * It assumes (based on our design):
 *  - FileSystemTree#getRoot() returns a non-null FolderNode
 *  - FolderNode has addFolder(String) and addFile(String, int) that return boolean
 *  - FileSystemNode has getDepth(), getHeight(), getSize(), getTotalNodeCount()
 *  - Navigator has processUserInputString(String) which prints results to System.out
 *
 * The last section tests the STRETCH CHALLENGE (the "find" command), which is
 * worth 5% of the overall grade. Its results are reported separately.
 */
public class FileSystemTester {

    private static int corePassed = 0;
    private static int coreFailed = 0;
    private static int stretchPassed = 0;
    private static int stretchFailed = 0;
    private static boolean inStretchSection = false;

    public static void main(String[] args) {

        // 1. Construct a tree and check root
        FileSystemTree tree = new FileSystemTree();
        FolderNode root = tree.getRoot();

        if (root == null) {
            System.out.println("[FAIL] Root is null. FileSystemTree.getRoot() must return a non-null root folder.");
            System.out.println("       Nothing else can be tested until this is fixed.");
            return;
        }
        pass("Root is non-null.");

        section("Building a small structure under root", FileSystemTester::testBuilding);
        section("Depth, height, size and node count", FileSystemTester::testMetrics);
        section("Children and lookup by name", FileSystemTester::testChildren);
        section("Full paths (toString)", FileSystemTester::testPaths);
        section("Navigator commands", FileSystemTester::testNavigator);
        section("Navigator with bad input", FileSystemTester::testNavigatorBadInput);

        inStretchSection = true;
        section("STRETCH CHALLENGE (5% of the overall grade): find", FileSystemTester::testFindStretch);
        inStretchSection = false;

        System.out.println("\n=== Summary ===");
        System.out.println("Core assignment: " + corePassed + " passed, " + coreFailed + " failed");
        System.out.println("Stretch challenge (find), worth 5% of the overall grade: "
                + stretchPassed + " passed, " + stretchFailed + " failed");
    }

    // ------------------------------------------------------------------
    // Core sections
    // ------------------------------------------------------------------

    /** Adding files and folders, including duplicate names. */
    private static void testBuilding() {
        FolderNode root = new FileSystemTree().getRoot();

        checkEquals("addFolder(\"docs\") on an empty root", true, root.addFolder("docs"));
        checkEquals("addFolder(\"src\")", true, root.addFolder("src"));
        checkEquals("addFile(\"main.java\", 120)", true, root.addFile("main.java", 120));
        checkEquals("addFile(\"README.md\", 80)", true, root.addFile("README.md", 80));

        checkEquals("addFolder(\"docs\") a second time is rejected", false, root.addFolder("docs"));
        checkEquals("addFile(\"main.java\", 5) a second time is rejected", false, root.addFile("main.java", 5));
        checkEquals("addFile(\"docs\", 5) is rejected because a folder has that name", false, root.addFile("docs", 5));
        checkEquals("addFolder(\"README.md\") is rejected because a file has that name", false, root.addFolder("README.md"));

        checkEquals("Root node count after the rejected adds", 5, root.getTotalNodeCount());
        checkEquals("Root size after the rejected adds", 200, root.getSize());
    }

    /** Depth, height, size and node count on a flat tree and then a nested one. */
    private static void testMetrics() {
        FolderNode root = new FileSystemTree().getRoot();
        root.addFolder("docs");
        root.addFolder("src");
        root.addFile("main.java", 120);
        root.addFile("README.md", 80);

        checkEquals("Root depth", 0, root.getDepth());
        checkEquals("Root height (children only)", 1, root.getHeight());
        checkEquals("Root size (120 + 80)", 200, root.getSize());
        checkEquals("Root node count (root + 2 folders + 2 files)", 5, root.getTotalNodeCount());

        // Extend to:  /docs/reports/q1.txt (50)  and  /docs/notes.txt (30)
        FolderNode docs = folder(root, "docs");
        docs.addFolder("reports");
        docs.addFile("notes.txt", 30);
        FolderNode reports = folder(docs, "reports");
        reports.addFile("q1.txt", 50);
        FileSystemNode q1 = reports.getChildByName("q1.txt");
        FolderNode src = folder(root, "src");

        checkEquals("Root height with nesting", 3, root.getHeight());
        checkEquals("Root size with nesting (120 + 80 + 30 + 50)", 280, root.getSize());
        checkEquals("Root node count with nesting", 8, root.getTotalNodeCount());

        checkEquals("docs depth", 1, docs.getDepth());
        checkEquals("docs height", 2, docs.getHeight());
        checkEquals("docs size (30 + 50)", 80, docs.getSize());
        checkEquals("docs node count", 4, docs.getTotalNodeCount());

        checkEquals("reports depth", 2, reports.getDepth());
        checkEquals("reports height", 1, reports.getHeight());

        checkEquals("q1.txt depth", 3, q1.getDepth());
        checkEquals("q1.txt height (file)", 0, q1.getHeight());
        checkEquals("q1.txt size (file)", 50, q1.getSize());
        checkEquals("q1.txt node count (file)", 1, q1.getTotalNodeCount());

        checkEquals("src height (empty folder)", 0, src.getHeight());
        checkEquals("src size (empty folder)", 0, src.getSize());
        checkEquals("src node count (empty folder)", 1, src.getTotalNodeCount());
    }

    /** getChildren and getChildByName. */
    private static void testChildren() {
        FolderNode root = buildSampleTree();

        List<FileSystemNode> children = root.getChildren();
        check("getChildren() returns a non-null list", children != null, "got null");
        if (children != null) {
            checkEquals("Root has 4 direct children", 4, children.size());
        }

        FileSystemNode docs = root.getChildByName("docs");
        check("getChildByName(\"docs\") finds the folder", docs != null && docs.isFolder(), "got " + docs);
        FileSystemNode main = root.getChildByName("main.java");
        check("getChildByName(\"main.java\") finds the file", main != null && !main.isFolder(), "got " + main);
        check("getChildByName(\"missing\") returns null", root.getChildByName("missing") == null, "got a node");
        check("getChildByName only looks at direct children (q1.txt is deeper)",
                root.getChildByName("q1.txt") == null, "got a node");
        if (docs != null) {
            check("A child's parent is the folder it was added to", docs.getParent() == root,
                    "got " + docs.getParent());
        }
    }

    /** toString builds the full path from the root. */
    private static void testPaths() {
        FolderNode root = buildSampleTree();
        FolderNode docs = folder(root, "docs");
        FolderNode reports = folder(docs, "reports");

        System.out.println("Root toString(): " + root.toString());
        checkPath("Root path", "/", root.toString(), false);
        checkPath("docs path", "/docs", docs.toString(), true);
        checkPath("reports path", "/docs/reports", reports.toString(), true);
        checkPath("main.java path", "/main.java", String.valueOf(root.getChildByName("main.java")), false);
        checkPath("q1.txt path", "/docs/reports/q1.txt", String.valueOf(reports.getChildByName("q1.txt")), false);
    }

    /** Core Navigator commands, checked through their printed output. */
    private static void testNavigator() {
        Navigator nav = new Navigator(new FileSystemTree());

        checkPath("pwd at start", "/", run(nav, "pwd").trim(), false);

        run(nav, "mkdir docs");
        run(nav, "touch a.txt 100");
        String listing = run(nav, "ls");
        check("ls shows docs and a.txt", listing.contains("docs") && listing.contains("a.txt"),
                "printed: " + show(listing));

        checkContains("count at root (root + docs + a.txt)", "3", run(nav, "count"));
        checkContains("size at root", "100", run(nav, "size"));
        checkContains("height at root", "1", run(nav, "height"));
        checkContains("depth at root", "0", run(nav, "depth"));

        run(nav, "cd docs");
        checkPath("pwd after cd docs", "/docs", run(nav, "pwd").trim(), true);
        checkContains("depth inside docs", "1", run(nav, "depth"));

        run(nav, "mkdir reports");
        run(nav, "cd reports");
        checkPath("pwd after cd reports", "/docs/reports", run(nav, "pwd").trim(), true);

        run(nav, "cd ..");
        checkPath("pwd after cd ..", "/docs", run(nav, "pwd").trim(), true);
        run(nav, "cd .");
        checkPath("pwd after cd .", "/docs", run(nav, "pwd").trim(), true);
        run(nav, "cd /");
        checkPath("pwd after cd /", "/", run(nav, "pwd").trim(), false);
        run(nav, "cd ..");
        checkPath("pwd after cd .. at the root", "/", run(nav, "pwd").trim(), false);

        run(nav, "cd /docs/reports");
        checkPath("pwd after cd /docs/reports (absolute path)", "/docs/reports", run(nav, "pwd").trim(), true);
        run(nav, "cd ../..");
        checkPath("pwd after cd ../..", "/", run(nav, "pwd").trim(), false);
        run(nav, "cd docs/reports");
        checkPath("pwd after cd docs/reports (relative path)", "/docs/reports", run(nav, "pwd").trim(), true);
        run(nav, "cd /");

        String treeOutput = run(nav, "tree");
        check("tree shows docs, reports and a.txt",
                treeOutput.contains("docs") && treeOutput.contains("reports") && treeOutput.contains("a.txt"),
                "printed: " + show(treeOutput));

        checkContains("Unknown commands are reported", "Unrecognized command", run(nav, "dance"));
    }

    /** Bad input must print a message, not crash, and must not change anything. */
    private static void testNavigatorBadInput() {
        Navigator nav = new Navigator(new FileSystemTree());
        run(nav, "mkdir docs");
        run(nav, "touch a.txt 100");

        checkNoCrash(nav, "cd nope");
        checkPath("cd to a missing folder leaves you where you were", "/", run(nav, "pwd").trim(), false);
        checkNoCrash(nav, "cd a.txt");
        checkPath("cd into a file leaves you where you were", "/", run(nav, "pwd").trim(), false);
        checkNoCrash(nav, "cd docs/nope");
        checkPath("cd along a path that breaks part-way leaves you where you were", "/", run(nav, "pwd").trim(), false);

        checkNoCrash(nav, "cd");
        checkNoCrash(nav, "mkdir");
        checkNoCrash(nav, "touch");
        checkNoCrash(nav, "touch b.txt");
        checkNoCrash(nav, "touch b.txt abc");
        checkNoCrash(nav, "mkdir docs");
        checkNoCrash(nav, "touch a.txt 5");

        check("None of the bad commands created b.txt", !run(nav, "ls").contains("b.txt"), "ls shows b.txt");
        checkContains("Node count is unchanged by the bad commands (root + docs + a.txt)", "3", run(nav, "count"));
        checkContains("Size is unchanged by the duplicate touch", "100", run(nav, "size"));
    }

    // ------------------------------------------------------------------
    // STRETCH CHALLENGE (5% of the overall grade): find
    // ------------------------------------------------------------------

    private static void testFindStretch() {
        // Two different files are called notes.txt: /docs/notes.txt and /src/notes.txt
        FolderNode root = buildSampleTree();
        FolderNode docs = folder(root, "docs");
        folder(root, "src").addFile("notes.txt", 10);

        boolean[] found = new boolean[1];

        String output = capture(() -> found[0] = root.containsNameRecursive("notes.txt"));
        checkEquals("containsNameRecursive(\"notes.txt\") from the root", true, found[0]);
        check("...prints both matching paths",
                output.contains("/docs/notes.txt") && output.contains("/src/notes.txt"),
                "printed: " + show(output));

        output = capture(() -> found[0] = root.containsNameRecursive("q1.txt"));
        checkEquals("containsNameRecursive(\"q1.txt\") finds a deeply nested file", true, found[0]);
        checkContains("...prints its full path", "/docs/reports/q1.txt", output);

        output = capture(() -> found[0] = root.containsNameRecursive("reports"));
        checkEquals("containsNameRecursive(\"reports\") finds a folder", true, found[0]);
        checkContains("...prints its full path", "/docs/reports", output);

        found[0] = true;
        capture(() -> found[0] = root.containsNameRecursive("missing.txt"));
        checkEquals("containsNameRecursive(\"missing.txt\")", false, found[0]);

        output = capture(() -> found[0] = docs.containsNameRecursive("notes.txt"));
        check("Searching from docs only reports matches under docs",
                found[0] && output.contains("/docs/notes.txt") && !output.contains("/src/notes.txt"),
                "returned " + found[0] + ", printed: " + show(output));

        // The same search through the Navigator "find" command
        Navigator nav = new Navigator(new FileSystemTree());
        run(nav, "mkdir docs");
        run(nav, "mkdir src");
        run(nav, "cd docs");
        run(nav, "touch notes.txt 30");
        run(nav, "cd /src");
        run(nav, "touch notes.txt 10");
        run(nav, "cd /");

        output = run(nav, "find notes.txt");
        check("find notes.txt from the root prints both paths",
                output.contains("/docs/notes.txt") && output.contains("/src/notes.txt"),
                "printed: " + show(output));

        run(nav, "cd docs");
        output = run(nav, "find notes.txt");
        check("find notes.txt from inside docs prints only the docs match",
                output.contains("/docs/notes.txt") && !output.contains("/src/notes.txt"),
                "printed: " + show(output));

        checkNoCrash(nav, "find missing.txt");
        checkNoCrash(nav, "find");
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Builds:
     *   /
     *     docs/
     *       reports/
     *         q1.txt   (50)
     *       notes.txt  (30)
     *     src/
     *     main.java    (120)
     *     README.md    (80)
     */
    private static FolderNode buildSampleTree() {
        FolderNode root = new FileSystemTree().getRoot();
        root.addFolder("docs");
        root.addFolder("src");
        root.addFile("main.java", 120);
        root.addFile("README.md", 80);
        FolderNode docs = folder(root, "docs");
        docs.addFolder("reports");
        docs.addFile("notes.txt", 30);
        folder(docs, "reports").addFile("q1.txt", 50);
        return root;
    }

    /** Looks up a direct child that is expected to be a folder. */
    private static FolderNode folder(FolderNode parent, String name) {
        FileSystemNode child = parent.getChildByName(name);
        if (child == null || !child.isFolder()) {
            throw new IllegalStateException("could not find folder \"" + name
                    + "\" (check addFolder and getChildByName)");
        }
        return (FolderNode) child;
    }

    /** Runs one section and reports a failure instead of stopping if it throws. */
    private static void section(String title, Runnable body) {
        System.out.println("\n=== " + title + " ===");
        try {
            body.run();
        } catch (RuntimeException | StackOverflowError e) {
            fail("This section stopped early: " + e);
        }
    }

    /** Runs an action and returns everything it printed to System.out. */
    private static String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            action.run();
        } finally {
            System.out.flush();
            System.setOut(original);
        }
        return buffer.toString();
    }

    /** Sends one command line to the navigator and returns what it printed. */
    private static String run(Navigator nav, String command) {
        return capture(() -> nav.processUserInputString(command));
    }

    private static void checkNoCrash(Navigator nav, String command) {
        try {
            run(nav, command);
            pass("\"" + command + "\" does not crash");
        } catch (RuntimeException | StackOverflowError e) {
            fail("\"" + command + "\" crashed with " + e);
        }
    }

    private static void checkEquals(String description, Object expected, Object actual) {
        check(description, expected.equals(actual), "expected " + expected + " but got " + actual);
    }

    private static void checkContains(String description, String expectedPart, String actual) {
        check(description, actual.contains(expectedPart),
                "expected output containing \"" + expectedPart + "\" but printed: " + show(actual));
    }

    /** Compares paths; folders may optionally end with a trailing "/". */
    private static void checkPath(String description, String expected, String actual, boolean trailingSlashAllowed) {
        boolean matches = expected.equals(actual)
                || (trailingSlashAllowed && (expected + "/").equals(actual));
        check(description, matches, "expected \"" + expected + "\" but got \"" + actual + "\"");
    }

    private static void check(String description, boolean condition, String detailsIfFailed) {
        if (condition) {
            pass(description);
        } else {
            fail(description + " -- " + detailsIfFailed);
        }
    }

    private static void pass(String message) {
        System.out.println("[PASS] " + message);
        if (inStretchSection) {
            stretchPassed++;
        } else {
            corePassed++;
        }
    }

    private static void fail(String message) {
        System.out.println("[FAIL] " + message);
        if (inStretchSection) {
            stretchFailed++;
        } else {
            coreFailed++;
        }
    }

    /** Makes captured output readable on one line. */
    private static String show(String output) {
        String trimmed = output.trim();
        return trimmed.isEmpty() ? "(nothing)" : "\"" + trimmed.replace("\r", "").replace("\n", "\\n") + "\"";
    }
}
