import java.util.Arrays;

public class RecursionTester {
    public static void main(String[] args) {
        // need to test printListInReverse


        // testing combineSortedArrays

        int[] a = new int[1];
        a[0] = 6;

        int[] b = new int[3];
        b[0] = 2;
        b[1] = 6;
        b[2] = 7;

        int[] sorted = Recursion.combineSortedArrays(a, b);
        System.out.println(Arrays.toString(sorted));

        // need to test infection thing

        // testing countNonConsecutiveSubsets

        System.out.println(Recursion.countNonConsecutiveSubsets(3));

        // testing countWaysToJumpUpStairs

        System.out.println(Recursion.countWaysToJumpUpStairs(2));
        System.out.println(Recursion.countWaysToJumpUpStairs(4));
        System.out.println(Recursion.countWaysToJumpUpStairs(5));

        // testing printSubsets

        Recursion.printSubsets("abc");
        Recursion.printSubsets("a");
        
        // testing printPermutations

        Recursion.printPermutations("abc");
    }
}
