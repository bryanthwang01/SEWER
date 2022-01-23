package diver;

import graph.FleeState;
import graph.Node;
import graph.NodeStatus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

import graph.FindState;
import graph.SewerDiver;

public class McDiver extends SewerDiver {

	/** Find the ring in as few steps as possible. Once you get there, <br>
	 * you must return from this function in order to pick<br>
	 * it up. If you continue to move after finding the ring rather <br>
	 * than returning, it will not count.<br>
	 * If you return from this function while not standing on top of the ring, <br>
	 * it will count as a failure.
	 *
	 * There is no limit to how many steps you can take, but you will receive<br>
	 * a score bonus multiplier for finding the ring in fewer steps.
	 *
	 * At every step, you know only your current tile's ID and the ID of all<br>
	 * open neighbor tiles, as well as the distance to the ring at each of <br>
	 * these tiles (ignoring walls and obstacles).
	 *
	 * In order to get information about the current state, use functions<br>
	 * currentLocation(), neighbors(), and distanceToRing() in state.<br>
	 * You know you are standing on the ring when distanceToRing() is 0.
	 *
	 * Use function moveTo(long id) in state to move to a neighboring<br>
	 * tile by its ID. Doing this will change state to reflect your new position.
	 *
	 * A suggested first implementation that will always find the ring, but <br>
	 * likely won't receive a large bonus multiplier, is a depth-first walk. <br>
	 * Some modification is necessary to make the search better, in general. */
	@Override
	public void find(FindState state) {
		// TODO : Find the ring and return.
		// DO NOT WRITE ALL THE CODE HERE. DO NOT MAKE THIS METHOD RECURSIVE.
		// Instead, write your method (it may be recursive) elsewhere, with a
		// good specification, and call it from this one.
		//
		// Working this way provides you with flexibility. For example, write
		// one basic method, which always works. Then, make a method that is a
		// copy of the first one and try to optimize in that second one.
		// If you don't succeed, you can always use the first one.
		//
		// Use this same process on the second method, flee.
		
		find_dfs_iter(state);
		//find_dfs(state, new HashMap<Long, Boolean>());
	}
	
	private boolean find_dfs(FindState state, HashMap<Long, Boolean> visited) {
		if (state.distanceToRing() == 0)
			return true;
		
		ArrayList<NodeStatus> neighbors = new ArrayList<NodeStatus>(state.neighbors());
		Collections.sort(neighbors);
		long original_id = state.currentLocation();
		
		for (NodeStatus ns : neighbors) {
			long id = ns.getId();
			
			if (!visited.containsKey(id)) {
				visited.put(id, true);
				state.moveTo(id);
				if (find_dfs(state, visited)) return true;
				state.moveTo(original_id);
			}
		}
		return false;
	}
	
	private void find_dfs_iter(FindState state) {
		HashMap<Long, Boolean> visited = new HashMap<Long, Boolean>();
		
		LinkedList<Pair> stack = new LinkedList<Pair>();
		visited.put(state.currentLocation(), true);
		
		while(true) {
			int numNeighbors = 0;
			long original = state.currentLocation();
			ArrayList<NodeStatus> neighbors = new ArrayList<NodeStatus>(state.neighbors());
			Collections.sort(neighbors);
			boolean movable = false;
			for (NodeStatus ns : neighbors) {
				long id = ns.getId();
				
				if (!visited.containsKey(id)) {
					if (!movable) {
						visited.put(id, true);
						state.moveTo(id);
						movable = true;
					}
					if (state.distanceToRing() == 0) return;
					numNeighbors++;
				}
			}
			stack.add(new Pair(original, numNeighbors));
			
			if (!movable)
			{
				// find the shortest way to get to node with branched path and skip intermediate nodes.
				stack.pollLast();
				int branchidx = stack.size()-1;
				while (stack.get(branchidx).neighbors == 1)
					branchidx--;
				for (int i=branchidx; i<stack.size(); i++) {
					if (this.contains(state.neighbors(), stack.get(i).id)) {
						while(stack.peekLast().id != stack.get(i).id)
							stack.pollLast();
						state.moveTo(stack.pollLast().id);
						break;
					}
				}
			}
		}
	}
	
	private boolean contains(Collection<NodeStatus> neighbors, long id) {
		for (NodeStatus ns : neighbors) {
			if (ns.getId() == id)
				return true;
		}
		return false;
	}
	

	/** Flee --get out of the sewer system before the steps are all used, trying to <br>
	 * collect as many coins as possible along the way. McDiver must ALWAYS <br>
	 * get out before the steps are all used, and this should be prioritized above<br>
	 * collecting coins.
	 *
	 * You now have access to the entire underlying graph, which can be accessed<br>
	 * through FleeState. currentNode() and exit() will return Node objects<br>
	 * of interest, and getNodes() will return a collection of all nodes on the graph.
	 *
	 * You have to get out of the sewer system in the number of steps given by<br>
	 * stepToGo(); for each move along an edge, this number is <br>
	 * decremented by the weight of the edge taken.
	 *
	 * Use moveTo(n) to move to a node n that is adjacent to the current node.<br>
	 * When n is moved-to, coins on node n are automatically picked up.
	 *
	 * You must return from this function while standing at the exit. Failing <br>
	 * to do so before steps run out or returning from the wrong node will be<br>
	 * considered a failed run.
	 *
	 * Initially, there are enough steps to get from the starting point to the<br>
	 * exit using the shortest path, although this will not collect many coins.<br>
	 * For this reason, a good starting solution is to use the shortest path to<br>
	 * the exit. */
	@Override
	public void flee(FleeState state) {
		// TODO: Get out of the sewer system before the steps are used up.
		// DO NOT WRITE ALL THE CODE HERE. Instead, write your method elsewhere,
		// with a good specification, and call it from this one.

		// possible substitution: find nearest coin, and if length(here -> coin) + length(coin -> exit) < steps, go to the coin. 
		// repeat while this holds and then move to the exit.
		//this.directMove(state);
		this.greedyMove(state);
		return;
	}
	
	/*
	private void directMove(FleeState state) {
		this.move(state, state.currentNode(), state.exit());
		return;
	}*/
	
	private void move(FleeState state, Node from, Node to) {
		List<Node> path = A6.shortest(from, to);
		for (int i=1; i<path.size(); i++) {
			Node n = path.get(i);
			state.moveTo(n);
		}
	}
	
	private void greedyMove(FleeState state) {
		// Find the most efficient move (coin value / distance is high) coin and check its viability(can go there within given steps).
		// If it cannot be done, find the nearest coin and check its viability.
		// If it cannot be done also, move to exit.
		while(true) {
			Node efficient = efficienttWithCoin(state);
			Node nearest = nearestWithCoin(state);
			if (efficient != null && A6.pathSum(A6.shortest(state.currentNode(), efficient)) + A6.pathSum(A6.shortest(efficient, state.exit())) < state.stepsToGo()) {
				this.move(state, state.currentNode(), efficient);
			}
			else if (nearest != null && A6.pathSum(A6.shortest(state.currentNode(), nearest)) + A6.pathSum(A6.shortest(nearest, state.exit())) < state.stepsToGo()) {
				this.move(state, state.currentNode(), nearest);
			}
			else
				break;
		}
		this.move(state, state.currentNode(), state.exit());
	}
	
	private Node nearestWithCoin(FleeState state) {
		Collection<Node> nodes = state.allNodes();
		int dist = Integer.MAX_VALUE;
		Node nearest = null;
		for (Node n : nodes) {
			int newdist = A6.pathSum(A6.shortest(state.currentNode(), n));
			if (n.getTile().coins() != 0 && newdist < dist) {
				dist = newdist;
				nearest = n;
			}
		}
		return nearest;
	}
	
	private Node efficienttWithCoin(FleeState state) {
		Collection<Node> nodes = state.allNodes();
		int eff = Integer.MIN_VALUE;
		Node nearest = null;
		for (Node n : nodes) {
			try {
				int neweff = n.getTile().coins() / A6.pathSum(A6.shortest(state.currentNode(), n));
				if (n.getTile().coins() != 0 && neweff > eff) {
					eff = neweff;
					nearest = n;
				}
			}
			catch (ArithmeticException e) {
				continue;
			}
		}
		return nearest;
	}

	private class Pair {
		public long id;
		public int neighbors;
		
		public Pair(long i, int n) {
			this.id = i;
			this.neighbors = n;
		}
	}
}
