import java.util.ArrayList;

// Implements a BST with BinaryNode nodes

public class MyBST<E extends Comparable<E>> {
	
	private BinaryNode<E> root;  // holds the root of this BST

	// Constructor: creates an empty BST.
	public MyBST() {
		root = null;
	}

	public BinaryNode<E> getRoot() {
		return root;
	}
	
	public int getHeight() {
		return root.getHeight();
	}

	// Returns true if this BST contains value; otherwise returns false.
	public boolean contains(E value) {
		if (root == null) {
			return false;
		}
		BinaryNode<E> currentNode = root;
		while (true) {
			if (currentNode.getValue().compareTo(value) < 0) {
				if (!currentNode.hasRight()) {
					return false;
				}
				currentNode = currentNode.getRight();
			} else if (currentNode.getValue().compareTo(value) > 0) {
				if (!currentNode.hasLeft()) {
					return false;
				}
				currentNode = currentNode.getLeft();
			} else if (currentNode.getValue().equals(value)) {
				return true;
			}
		}
	}

	// Adds value to this BST, unless this tree already holds value.
	// Returns true if value has been added; otherwise returns false.
	public boolean add(E value) {
		if (contains(value)) {
			return false;
		} 

		if (root == null) {
			root = new BinaryNode<E>(value);
			return true;
		}

		BinaryNode<E> currentNode = root;
		while (true) {
			if (currentNode.getValue().compareTo(value) < 0) {
				if (currentNode.hasRight()) {
					currentNode = currentNode.getRight();
				} else {
					currentNode.setRight(new BinaryNode<E>(value));
					currentNode.getRight().setParent(currentNode);
					updateHeight(currentNode);
					return true;
				}
			} else {
				if (currentNode.hasLeft()) {
					currentNode = currentNode.getLeft();
				} else {
					currentNode.setLeft(new BinaryNode<E>(value));
					currentNode.getLeft().setParent(currentNode);
					updateHeight(currentNode);
					return true;
				}
			}
		}
	}

	// I (James Esser) added ts method (it's not in the assignment)
	// Updates the height of the node passed as the parameter and 
	// goes up the branch to update more (idk if ts is the proper terminology)
	public void updateHeight(BinaryNode<E> node) {
		int leftHeight = -1;
		int rightHeight = -1;

		if (node.hasLeft()) {
			leftHeight = node.getLeft().getHeight();
		}
		if (node.hasRight()) {
			rightHeight = node.getRight().getHeight();
		}

		if (rightHeight > leftHeight) {
			node.setHeight(rightHeight + 1);
		} else if (leftHeight > rightHeight) {
			node.setHeight(leftHeight + 1);
		} else {
			node.setHeight(leftHeight + 1);
		}

		if (node.getParent() != null) {
			updateHeight(node.getParent());
		}
	}

	// Removes value from this BST.  Returns true if value has been
	// found and removed; otherwise returns false.
	// If removing a node with two children: replace it with the
	//  largest node in the right subtree
	public boolean remove(E value) {
		BinaryNode<E> toBeRemoved = find(value);
		
		if (toBeRemoved == null) {
			return false;
		}

		if (!toBeRemoved.hasLeft() && !toBeRemoved.hasRight()) {
			if (toBeRemoved.getParent() == null) {
				root = null;
				return true;
			}

			if (toBeRemoved.getParent().getRight() == toBeRemoved) {
				toBeRemoved.getParent().setRight(null);
			} else {
				toBeRemoved.getParent().setLeft(null);
			}
			updateHeight(toBeRemoved.getParent());
			toBeRemoved.setParent(null);
			return true;
		} else if (!toBeRemoved.hasLeft() && toBeRemoved.hasRight()) {
			if (toBeRemoved.getParent() == null) {
				root = toBeRemoved.getRight();
				root.setParent(null);
				return true;
			}

			if (toBeRemoved.getParent().getRight() == toBeRemoved) {
				toBeRemoved.getParent().setRight(toBeRemoved.getRight());
			} else {
				toBeRemoved.getParent().setLeft(toBeRemoved.getRight());		
			}
			toBeRemoved.getRight().setParent(toBeRemoved.getParent());
			updateHeight(toBeRemoved.getRight());
			return true;
		} else if (toBeRemoved.hasLeft() && !toBeRemoved.hasRight()) {
			if (toBeRemoved.getParent() == null) {
				root = toBeRemoved.getLeft();
				root.setParent(null);
				return true;
			}

			if (toBeRemoved.getParent().getRight() == toBeRemoved) {
				toBeRemoved.getParent().setRight(toBeRemoved.getLeft());
			} else {
				toBeRemoved.getParent().setLeft(toBeRemoved.getLeft());
			}
			toBeRemoved.getLeft().setParent(toBeRemoved.getParent());
			updateHeight(toBeRemoved.getLeft());
			return true;
		} else {
			// E newValue = min(toBeRemoved.getRight());  <- this is what I had done initially (but the tester didn't like it)
			E newValue = max(toBeRemoved.getLeft());
			remove(newValue);
			toBeRemoved.setValue(newValue);
			return true;
		}
	}

	// I (James Esser) added ts method to help with remove()
	// it's kinda similar to contains()
	public BinaryNode<E> find(E value) {
		if (!contains(value)) {
			return null;
		}

		BinaryNode<E> currentNode = root;

		while (true) {
			if (currentNode.getValue().equals(value)) {
				return currentNode;
			} else if (currentNode.getValue().compareTo(value) < 0) {
				currentNode = currentNode.getRight();
			} else if (currentNode.getValue().compareTo(value) > 0) {
				currentNode = currentNode.getLeft();
			}
		}
	}
	
	// Returns the minimum in the tree
	public E min() {
		if (root == null) {
			return null;
		}

		BinaryNode<E> currentNode = root;
		while (currentNode.hasLeft()) {
			currentNode = currentNode.getLeft();
		}
		return currentNode.getValue();
	}

	// i'm (James Esser) adding ts to help with remove()
	public E min(BinaryNode<E> start) {
		BinaryNode<E> currentNode = start;
		while (currentNode.hasLeft()) {
			currentNode = currentNode.getLeft();
		}
		return currentNode.getValue();
	}
	
	// Returns the maximum in the tree.
	public E max() {
		if (root == null) {
			return null;
		}

		BinaryNode<E> currentNode = root;
		while (currentNode.hasRight()) {
			currentNode = currentNode.getRight();
		}
		return currentNode.getValue();
	}

	// i'm (James Esser) adding ts to help with remove()
	public E max(BinaryNode<E> start) {
		BinaryNode<E> currentNode = start;
		while (currentNode.hasRight()) {
			currentNode = currentNode.getRight();
		}
		return currentNode.getValue();
	}

	// Returns a bracket-surrounded, comma separated list of the contents of the nodes, in order
	// e.g. [Apple, Cranberry, Durian, Mango]
	public String toString() {
		if (root == null) {
			return "[]";
		}

		ArrayList<E> orderedValues = new ArrayList<E>();
		toStringHelper(root, orderedValues);
		String result = "[";
		for (int i = 0; i < orderedValues.size() - 1; i++) {
			result += "" + orderedValues.get(i) + ", ";
		}
		result += "" + orderedValues.get(orderedValues.size() - 1) + "]";
		return result;
	}

	// i'm (James Esser) adding ts to help with toString()
	public void toStringHelper(BinaryNode<E> current, ArrayList<E> values) {
		if (current == null) {
			return;
		}

		toStringHelper(current.getLeft(), values);
		values.add(current.getValue());
		toStringHelper(current.getRight(), values);
	}


}
