/*
 * Course Prerequisites System
 * ---------------------------------------------------------
 * This application models university course dependencies using a 
 * Directed Graph to perform topological sorting and cycle detection.
 * * Developed for: CSC301 - Data Structures and Algorithms
 * Institution: Abu Dhabi University
 */

import java.util.*;

public class CoursePrerequisitesApp {
	// create directed graph object to store all courses & its prerequisite links
	private static DirectedGraph<String> graph = new DirectedGraph<>();

	public static void main(String[] args) {
		int userChoice;
		do {
			displayMenu();
			userChoice = userMenuChoice();
			switch (userChoice) {
			case 1:
				addCourse();
				break; // 1 - Add a new course
			case 2:
				addPrerequisite();
				break; // 2 - Define a prerequisite between two courses
			case 3:
				displayPrerequisites();
				break; // 3 - Display prerequisites for a given course
			case 4:
				topologicalSort();
				break; // 4 - Find a valid course order (topological sort)
			case 5:
				detectCycle();
				break; // 5 - Detect cycles in the prerequisite graph
			case 6:
				removeCourse();
				break; // 6 - Remove a course from the system
			case 7:
				recommendCourses();
				break; // 7 - Advanced feature to recommend next courses based on the completed courses
			default:
				System.out.println("Thank you for using the Course Prerequisites System. Goodbye!");
			}
		} while (userChoice != 0);
	}

	public static void displayMenu() {
		System.out.println("\n---------------------------------------------------------");
		System.out.println("Course Prerequisites System");
		System.out.println("---------------------------------------------------------");
		System.out.println("1 - Add a new course");
		System.out.println("2 - Define a prerequisite between two courses");
		System.out.println("3 - Display prerequisites for a course");
		System.out.println("4 - Find a valid course order (topological sort)");
		System.out.println("5 - Detect cycles in the prerequisite graph");
		System.out.println("6 - Remove a course from the system");
		System.out.println("7 - Recommend next courses");
		System.out.println("0 - Quit");
		System.out.println("---------------------------------------------------------");
	}

	public static int userMenuChoice() {
		Scanner input = new Scanner(System.in);
		int choice;
		do {
			System.out.print("Your choice (0 - 7): ");
			choice = input.nextInt();
		} while (choice > 7 || choice < 0);
		return choice;
	}

	// ---------- option 1 Add a Course
	public static void addCourse() {
		Scanner input = new Scanner(System.in);
		System.out.print("Enter course code: ");
		String course = input.nextLine();
		course = course.toUpperCase();
		course = course.replace(" ", "");
		boolean added = graph.addVertex(course);
		if (added) {
			System.out.println("Added course: " + course);
		} else {
			System.out.println("Course already exists: " + course);
		}
	}

	// ---------- option 2 Add a Prerequisite
	public static void addPrerequisite() {
		Scanner input = new Scanner(System.in);

		// Let user enter prerequisite course
		System.out.print("Enter prerequisite course code: ");
		String prereq = input.nextLine();
		prereq = prereq.toUpperCase();
		prereq = prereq.replace(" ", "");
		if (prereq.isEmpty()) {
			System.out.println("Course code cannot be empty.");
			return;
		}

		int prereqIndex = graph.getIndex(prereq);
		if (prereqIndex == -1) {
			System.out.println("Course not found: " + prereq);
			return;
		}

		// Let user enter dependent course if prereq exists
		System.out.print("Enter course that requires the prerequisite: ");
		String course = input.nextLine().toUpperCase();

		if (course.isEmpty()) {
			System.out.println("Course code cannot be empty.");
			return;
		}

		int courseIndex = graph.getIndex(course);
		if (courseIndex == -1) {
			System.out.println("Course not found: " + course);
			return;
		}

		// Prevent self loop, if user enters same 2 courses
		if (prereqIndex == courseIndex) {
			System.out.println("A course cannot be a prerequisite of itself.");
			return;
		}

		// Check if prerequisite already exists to prevents duplicate edge -
		if (graph.getNeighbors(prereqIndex).contains(courseIndex)) {// getNeighbors is list of prereqIndex
			System.out.println("Prerequisite already exists: " + prereq + " → " + course);
			return;
		}

		// Add directed edge from prereq to course
		boolean added = graph.addEdge(prereqIndex, courseIndex);
		if (added) {
			System.out.println(prereq + " is now a prerequisite for " + course);
		} else {
			System.out.println("Failed to add prerequisite. Please check your input.");
		}
	}

	// ---------- 3 Display Prerequisites for a Course
	public static void displayPrerequisites() {
//Iterative DFS that travels backward through edges (from a course to its prerequisites).
// Finds all prerequisites for a course by traversing backwards:
// take the course → find who points to it → mark as visited →
// push them in stack to explore their own prerequisites.
		Scanner input = new Scanner(System.in);
		System.out.print("Enter course code to display prerequisites for: ");
		String course = input.nextLine();
		course = course.toUpperCase();
		course = course.replace(" ", "");
		if (course.isEmpty()) {
			System.out.println("Course code cannot be empty.");
			return;
		}

		// Check if course exists
		if (!graph.getVertices().contains(course)) { // could've used getIndex like previous method, needed later
			System.out.println("Course not found: " + course);
			return;
		}

		int courseIndex = graph.getIndex(course);
		List<String> visited = new ArrayList<>(); // to store unique prerequisites
		Stack<Integer> stack = new Stack<>(); // will act as our own stack
		stack.push(courseIndex);

		// Explore graph iteratively
		while (!stack.isEmpty()) {
			int current = stack.pop(); // pop last course

			// Find all courses that point to 'current'
			for (int i = 0; i < graph.getSize(); i++) {
				if (graph.getNeighbors(i).contains(current)) {
					String prereq = graph.getVertex(i);

					if (!visited.contains(prereq)) {
						visited.add(prereq);
						stack.push(i); // check its own prerequisites
					}
				}
			}
		}

		// Display results
		System.out.println("Prerequisites for " + course + ":");
		if (visited.isEmpty()) {
			System.out.print("  (No prerequisites)");
			return;
		}
		for (String c : visited) {
			System.out.println(" - " + c);
		}

//“This method uses an iterative Depth-First Search (DFS) approach.
// It starts from the selected course, finds all courses that directly point to
// it, marks them as prerequisites, and then recursively (through the stack)
// explores each prerequisite’s own prerequisites until no more are left.”
	}

	// ---------- option 4 Topological Sort using Kahn's algorithm
	public static void topologicalSort() {
// Performs topological sorting using Kahn’s Algorithm: soritng in valid order that has dependencies using indegrees, queue
// count how many prerequisites (indegree) each course has →
// put all courses with 0 prerequisites into a queue →
// repeatedly remove one course, add it to the sorted list,
// and reduce the indegree of its dependent courses →
// when a dependent course’s indegree becomes 0, enqueue it →
// continue until queue is empty or a cycle is detected (so queue exits early).

		// sort courses by order a student should take without breaking any prerequisite
		int size = graph.getSize();
		if (size == 0) {
			System.out.println("There are no courses.");
			return;
		}

		int[] preCount = new int[size]; // array to store number of edges (indegree) on one vertex
		for (int i = 0; i < size; i++) {
			preCount[i] = 0; // all zeros by default - not required
		}

		// Count prerequisites for every course (in-degrees)
		for (int i = 0; i < size; i++) { // goes over every course
			for (int neighbor : graph.getNeighbors(i)) { // go to all courses that i point to, its neighbor
				// increase number of pre this course has by one
				preCount[neighbor]++;// preCount[2] = 0+1...=1+1...=2+1... if i = 2
			}
		}

		Queue<Integer> zeroPre = new LinkedList<>(); // add to queue for courses with 0 prere (indegree)
		for (int i = 0; i < size; i++) {
			if (preCount[i] == 0) {
				zeroPre.add(i);// these courses u can take immediately stored as index of vertices?
			}
		}

		List<String> sort = new ArrayList<>(); // now we sort (order) them to print

		// Kahn's main loop for topological sorting
		while (!zeroPre.isEmpty()) {
			int current = zeroPre.remove(); // remove first course (dequeue) with no prerequisites
			sort.add(graph.getVertex(current)); // add to sort for ordering

			// Reduce in-degree of neighbors that depended on courses with 0 prerequisites
			for (int neighbor : graph.getNeighbors(current)) {// neighbor is index based of v
				int count = preCount[neighbor]; // Get current number of prerequisites left for this neighbor
				count = count - 1; // Subtract 1 because we just finished one of its prerequisites
				preCount[neighbor] = count; // Update the preCount list

				if (count == 0) { // If the course now has zero prerequisites, add it to zeroPre
					zeroPre.add(neighbor);
				}
			}
		}

		// now check for cycles after sorting
		if (sort.size() != size) {// if all courses we added to sort that means there is no cycle
			System.out.println("Cycle detected, cannot do topological sort.");
			return;
		}

		System.out.println("Take courses in this order:");
		for (String c : sort) {
			System.out.println(" > " + c);
		}
	}

	// ---------- option 5 Cycle Detection
	public static void detectCycle() {
		int size = graph.getSize();

		if (size == 0) {
			System.out.println("No courses added yet to check for cycles.");
			return;
		}

		boolean[] visited = new boolean[size]; // false by default, visited[v] = true then course v is explored
		boolean[] inPath = new boolean[size];// inPath[v] = true then course v is currently in recursion stack

		for (int v = 0; v < size; v++) { // Check each course for cycles using DFS
			if (dfsCycleCheck(v, visited, inPath)) {
				System.out.println("Cycle detected, so courses can't be taken in order.");
				return;// end when cycle is found
			}
		}

		System.out.println("No cycles detected."); // print if the loop completes with no cycle
	}

	// Uses DFS traversal to detect any circular dependencies/cycles
	private static boolean dfsCycleCheck(int v, boolean[] visited, boolean[] inPath) {
//“We do a DFS on every course.
//If a course is found again while still being explored (still in the recursion path), that means a circular dependency exists — that’s a cycle.”

		if (inPath[v]) // base 1 check: if current course is revisited then cycle found
			return true;
		if (visited[v]) // base 2 check: already checked this vertex before so skip
			return false;

		visited[v] = true;
		inPath[v] = true;

		for (int w : graph.getNeighbors(v)) { // Explore all neighboring courses (edges from v)
			if (dfsCycleCheck(w, visited, inPath)) // recursive check for cycle
				return true;
		}

		inPath[v] = false; // done exploring this course v, set to false
		return false;
// explore each course → follow its prerequisites recursively → 
// mark courses currently in the path → 
// if a course is revisited while still in the path, a cycle exists → 
// if all courses finish without re-entry, no cycle is found.

	}

	// ---------- option 6 Remove a Course
	public static void removeCourse() {
		if (graph.getSize() == 0) {
			System.out.println("There are no courses to be removed yet.");
			return;
		}

		Scanner input = new Scanner(System.in);
		System.out.print("Enter the course code to remove: ");
		String course = input.nextLine();
		course = course.toUpperCase();
		course = course.replace(" ", "");

		int cIndex = graph.getIndex(course);// position of course
		if (cIndex == -1) {
			System.out.println("The course " + course + " was not found.");
			return;
		}

		// Remove all edges pointing TO this course
		for (int j = 0; j < graph.neighbors.size(); j++) {
			List<Integer> neighborList = graph.neighbors.get(j); // store the current neighbor list in a variable
			for (int i = 0; i < neighborList.size(); i++) { // iterate through the stored list to remove cIndex
				if (neighborList.get(i) == cIndex) {
					neighborList.remove(i);
					i--; // remove course and keep scanning
				}
			}
		}

		// Remove course vertex and its adjacency list
		graph.vertices.remove(cIndex); // delete from vertices list
		graph.neighbors.remove(cIndex); // remove adjacency list of course and what it connects to

		// Any index > cIndex must be decremented by one - Fix the index numbers inside
		for (int j = 0; j < graph.neighbors.size(); j++) {// all neighbor lists after deleting one course.
			List<Integer> neighborList = graph.neighbors.get(j); // store the current adjacency list
			for (int i = 0; i < neighborList.size(); i++) {
				if (neighborList.get(i) > cIndex) {
					int currentInd = neighborList.get(i); // get current index
					int newInd = currentInd - 1; // decrease it down by 1
					neighborList.set(i, newInd);// save it back - (1,neighborList.get(i)-1) instead of 2 above code
				}
			}
		}
		System.out.println("The course " + course + " was removed.");
	}

	// ---------- option 7 (Advanced feature 1) recommend courses user can take next
	public static void recommendCourses() {
// Recommends courses whose every prerequisite appears in the user’s completed list:
// for each uncompleted course v, scan all edges u→v; if any u is not completed, v is not eligible; otherwise print v.

		if (graph.getSize() == 0) {
			System.out.println("No courses available in the system.");
			return;
		}

		Scanner input = new Scanner(System.in);
		List<String> completedList = new ArrayList<>();
		System.out.println("Enter completed courses one by one (type 'done' to finish): ");

		while (true) {
			String course = input.nextLine().toUpperCase();
			if (course.equals("DONE"))
				break;
			if (!graph.getVertices().contains(course)) {// check if course exists in system
				System.out.println("Course '" + course + "' is not in the system. Please add it first.");
				continue;
			}
			if (!completedList.contains(course))// avoid duplicates
				completedList.add(course); // avoid duplicate only add to the list if not added
		}

		if (completedList.isEmpty()) {// no courses entered
			System.out.println("No courses entered.");
			return;
		}
		System.out.println("\nBased on your progress, you can now take:");

		boolean found = false;
		for (int v = 0; v < graph.getSize(); v++) {// loop through all courses in the graph
			String course = graph.getVertex(v);

			if (completedList.contains(course))
				continue; // already done so skip it

			boolean allPrereqsDone = true;
			// Check if every prerequisite of this course is in completedList
			for (int u = 0; u < graph.getSize(); u++) {// check every edge in the graph (u → v)
				for (int w : graph.getNeighbors(u)) {
					
					// if course v depends on u and u not in completed list → prerequisites not met
					if (w == v && !completedList.contains(graph.getVertex(u))) {
						allPrereqsDone = false;
						break;
					}
				}
				if (!allPrereqsDone)
					break;
			}

			if (allPrereqsDone) {// if all prerequisites satisfied → recommend the course
				System.out.println("- " + course);
				found = true;
			}
		}

		if (!found)// if no new courses are available to take
			System.out.println("No new courses can be taken yet.");
	}
}
