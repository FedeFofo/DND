import java.util.ArrayList;

public class Recursion {

	// Prints the value of every node in the singly linked list with the given head,
	// but in reverse
	public static void printListInReverse(ListNode head) {
		// if (head.getNext() == null) {
		// 	System.out.println(head.getValue());
		// }
		// printListInReverse(head.getNext());

		if (head.getNext() == null) {
			System.out.println(head.getValue());
		}
		printListInReverse(head.getNext());
		System.out.println(head.getValue());

	}

	// For the given 2D array of Strings, replaces the String at index[r][c]
	// with "infected" unless the String is "vaccinated";
	// also, any Strings they are orthogonally adjacent to
	// that are not "vaccinated" will also be infected, and any adjacent to
	// them as well etc.
	// Infecting someone who is already infected has no effect
	// Trying to infect outside the confines of the grid also has no effect
	// Precondition: grid has no null entries
	public static void infect(String[][] grid, int r, int c) {
		if (!grid[r][c].equals("vaccinated")) {
			grid[r][c] = "infected";
		}
		infect(grid, r - 1, c);
		infect(grid, r + 1, c);
		infect(grid, r, c - 1);
		infect(grid, r, c + 1);
	}

	// Subset: a smaller group or collection whose items or elements
	//		are all completely contained within a larger set.
	//
	// How many subsets are there of the numbers 1...n that contain NO consecutive integers?
	// e.g. for n = 4, the subsets are {}, {1}, {2}, {3}, {4}, {1, 3}, {1, 4}, {2, 4}
	// So 8 non-consecutive subsets!
	//
	// Subsets of 1,2,3,4 that DO contain consecutive integers are
	// {1,2}, {2,3}, {3,4}, {1,2,3}, {1,2,4}, {1,3,4}, {1,2,3,4}
	// Precondition: n > 0
	public static long countNonConsecutiveSubsets(int n) {
		if (n == 2) {
			return 3;
		} else if (n == 1) {
			return 2;
		}
		
		long a = countNonConsecutiveSubsets(n - 1);
		long b = countNonConsecutiveSubsets(n - 2);

		return a + b;
	}

	// A kid at the bottom of the stairs can jump up 1, 2, or 3 stairs at a time.
	// How many different ways can they jump up n stairs?
	// Jumping 1-1-2 is considered different than jumping 1-2-1
	// Precondition: n > 0
	public static long countWaysToJumpUpStairs(int n) {
		if (n == 1) {
			return 1;
		} else if (n == 2) {
			return 2;
		} else if (n == 3) {
			return 4;
		}

		long a = countWaysToJumpUpStairs(n - 1);
		long b = countWaysToJumpUpStairs(n - 2);
		long c = countWaysToJumpUpStairs(n - 3);

		return a + b + c;
	}

	// --------------------------------------------------------------------
	// NOTE:
	// Everything above the line does NOT require a recursive helper method
	// Everything below the line requires a recursive helper method
	// Any recursive helper method you write MUST have a comment describing:
	// 1) what the helper method does/returns
	// 2) include the role of each parameter in the helper method


	// Prints all the subsets of str on separate lines
	// For example, subsets("abc") would print out "", "a", "b", "c", "ab", "ac",
	// "bc", "abc"
	// Order is your choice
	// Precondition: String str has NO repeated characters
	public static void printSubsets(String str) {
		findSubsets("", str);
	}

	// helper method:
	// * prints all possible subsets given what has already been added to the subset
	// * parameters: chosen (what's already added to the subset), remaining (what still needs to be added to the subset or not)

	public static void findSubsets(String chosen, String remaining) {
		if (remaining.length() == 0) {
			System.out.println(chosen);
			return;
		}

		String newRemaining = remaining.substring(1);
		findSubsets(chosen + remaining.charAt(0), newRemaining);
		findSubsets(chosen, newRemaining);
	}

	// List contains a single String to start.
	// Prints all the permutations of str on separate lines
	// For example, permute("abc") could print out "abc", "acb", "bac", "bca",
	// "cab", "cba"
	// Order is your choice
	// Precondition: 	String str has no repeated characters
	public static void printPermutations(String str) {
		ArrayList<Character> everyLetter = new ArrayList<Character>();

		for (int i = 0; i < str.length(); i++) {
			everyLetter.add(str.charAt(i));
		}

		findPermutations("", everyLetter);
	}

	public static void findPermutations(String result, ArrayList<Character> availableLetters) {
		if (availableLetters.size() == 0) {
			System.out.println(result);
			return;
		}

		// for (int i = 0; i < availableLetters.size(); i++) {
		// 	ArrayList<Character> newAvailableLetters = availableLetters;
		// 	String newResult = result + newAvailableLetters.remove(i);
		// 	findPermutations(newResult, newAvailableLetters);
		// }

		for (Character letter : availableLetters) {
			ArrayList<Character> newAvailableLetters = availableLetters;
			newAvailableLetters.remove(letter);
			String newResult = result + letter;
			findPermutations(newResult, newAvailableLetters);
		}
	}

	// Performs a mergeSort on the given array of ints
	// Precondition: There are NO duplicates!!!
	public static void mergeSort(int[] ints) {
		
	}

	public static int[] combineSortedArrays(int[] a, int[] b) {
		int[] sorted = new int[a.length + b.length];
		int aPosition = 0;
		int bPosition = 0;

		for (int i = 0; i < sorted.length; i++) {
			if (aPosition == a.length) {
				sorted[i] = b[bPosition];
			} else if (bPosition == b.length) {
				sorted[i] = a[aPosition];
			} else if (a[aPosition] < b[bPosition]) {
				sorted[i] = a[aPosition];
				aPosition++;
			} else if (b[bPosition] < a[aPosition]) {
				sorted[i] = b[bPosition];
				bPosition++;
			} else {
				sorted[i] = a[aPosition];
				aPosition++;
				i++;
				sorted[i] = b[bPosition];
				bPosition++;
			}
		}

		return sorted;
	}

	// Performs a quickSort on the given array of ints
	// Use the middle element (index n/2) as the pivot
	// Precondition: There are NO duplicates!!!
	public static void quickSort(int[] ints) {

	}

	// Prints a sequence of moves (one on each line) to complete a Towers of Hanoi problem:
	// The towers are number 0, 1, 2, and each move should be printed in the form "1 -> 2",
	// meaning "take the top disk of tower 1 and put it on tower 2" etc.
	// All disks must end on tower 2.
	// Precondition: All disks start on tower 0
	public static void solveHanoi(int startingDisks) {
		
	}

	// You are partaking in a scavenger hunt!
	// You've gotten a secret instrument to find many of the most valuable
	// items, but they only appear at VERY SPECIFIC TIMES.
	// You have two arrays
	// 		times[] - Lists at which MINUTE an item becomes available.
	// Precondition: Times is sorted in ascending order.
	//    points[] - Points you score in the ScavHunt for the associated item
	// Precondition: Same length as times[]
	//
	// Problem is: Once you use the device to get an item, no other item will
	// appear for 5 minutes.  So if there is an item, for example, available at
	// time 23 and another at time 27, it's just not possible for you to take both.
	// You'll have to choose!
	// Note: You can take an item at time 23 and another at time 28
	// Write a method that returns the maximum POINTS you can get.
	//
	// Example: if times = [3, 7, 9] and points = [10, 15, 10]
	// Then the best possible result is getting the item at time 3 and the one at
	// time 9 for a total of 20 points, so it would return 20.
	public static int scavHunt(int[] times, int[] points) {
		return 0;
	}

}
