package hexlet.code.app.services;

import hexlet.code.app.dto.LoginRequest;
import hexlet.code.app.exceptions.UnauthorizedException;
import hexlet.code.app.models.User;
import hexlet.code.app.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthServiceImpl(
      UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  @Override
  public String login(LoginRequest request) {
    User user =
        userRepository
            .findByEmail(request.username())
            .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

    if (!passwordEncoder.matches(request.password(), user.getPassword())) {
      throw new UnauthorizedException("Invalid email or password");
    }

    return jwtService.generateToken(user.getEmail());
  }
}
