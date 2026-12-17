import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SortedArrayList<E extends Comparable<E>> extends MyArrayList<E>{

	List<E> convertedList = Arrays.asList(internalArray);
	
	@Override
	public boolean contains(E obj) {
		return convertedList.contains(obj);
	}
	
	//May not contain more than one of the same object
	@Override
	public boolean add(E obj) {
		int index = Collections.binarySearch(convertedList, obj);
		if (index < 0) {
			add(-index - 1, obj);
			return true;
		} else {
			return false;
		}
	}
	
	@Override
	public boolean remove(E obj) {
		int index = Collections.binarySearch(convertedList, obj);
		if (index < 0) {
			return false;
		} else {
			super.remove(obj);
			return true;
		}
	}
	
	public E min() {
		if (size() == 0) {
			return null;
		}
		return get(0);
	}
	
	public E max() {
		if (size() == 0) {
			return null;
		}
		return get(size() - 1);
	}
}
