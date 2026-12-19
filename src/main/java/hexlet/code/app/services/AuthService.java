package hexlet.code.app.services;

import hexlet.code.app.dto.LoginRequest;

public interface AuthService {

  String login(LoginRequest request);
}
