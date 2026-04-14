package poly.edu.service;

import java.util.*;

import org.springframework.stereotype.Service;

@Service
public class OnlineUserService {

	private final Set<String> users = new HashSet<>();

	public void add(String username) {
		users.add(username);
	}

	public void remove(String username) {
		users.remove(username);
	}

	public Set<String> getAll() {
		return users;
	}
}