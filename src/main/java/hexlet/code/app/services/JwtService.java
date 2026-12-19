package hexlet.code.app.services;

public interface JwtService {

  String generateToken(String email);
}
